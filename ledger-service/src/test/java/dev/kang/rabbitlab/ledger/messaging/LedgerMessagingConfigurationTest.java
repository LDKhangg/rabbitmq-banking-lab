package dev.kang.rabbitlab.ledger.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

class LedgerMessagingConfigurationTest {

    @Test
    void declaresMainQueueAndDeadLetterResources() {
        Declarables declarables = new LedgerMessagingConfiguration().ledgerTopology();

        var exchanges = declarables.getDeclarables().stream()
                .filter(TopicExchange.class::isInstance)
                .map(TopicExchange.class::cast)
                .collect(Collectors.toList());
        var queues = declarables.getDeclarables().stream()
                .filter(Queue.class::isInstance)
                .map(Queue.class::cast)
                .collect(Collectors.toList());
        var bindings = declarables.getDeclarables().stream()
                .filter(Binding.class::isInstance)
                .map(Binding.class::cast)
                .collect(Collectors.toList());

        assertThat(exchanges).extracting(TopicExchange::getName)
                .containsExactlyInAnyOrder(LedgerTopology.BANKING_EVENTS_EXCHANGE, LedgerTopology.BANKING_DEAD_LETTER_EXCHANGE);
        assertThat(queues).extracting(Queue::getName)
                .containsExactlyInAnyOrder(LedgerTopology.TRANSFER_APPROVED_QUEUE, LedgerTopology.TRANSFER_APPROVED_DEAD_LETTER_QUEUE);

        Queue mainQueue = queues.stream()
                .filter(queue -> queue.getName().equals(LedgerTopology.TRANSFER_APPROVED_QUEUE))
                .findFirst()
                .orElseThrow();
        assertThat(mainQueue.getArguments())
                .containsEntry("x-dead-letter-exchange", LedgerTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .containsEntry("x-dead-letter-routing-key", LedgerTopology.TRANSFER_APPROVED_DEAD_LETTER_ROUTING_KEY);

        assertThat(bindings).anySatisfy(binding -> {
            assertThat(binding.getExchange()).isEqualTo(LedgerTopology.BANKING_EVENTS_EXCHANGE);
            assertThat(binding.getDestination()).isEqualTo(LedgerTopology.TRANSFER_APPROVED_QUEUE);
            assertThat(binding.getRoutingKey()).isEqualTo(LedgerTopology.TRANSFER_APPROVED_ROUTING_KEY);
        });
        assertThat(bindings).anySatisfy(binding -> {
            assertThat(binding.getExchange()).isEqualTo(LedgerTopology.BANKING_DEAD_LETTER_EXCHANGE);
            assertThat(binding.getDestination()).isEqualTo(LedgerTopology.TRANSFER_APPROVED_DEAD_LETTER_QUEUE);
            assertThat(binding.getRoutingKey()).isEqualTo(LedgerTopology.TRANSFER_APPROVED_DEAD_LETTER_ROUTING_KEY);
        });
    }
}
