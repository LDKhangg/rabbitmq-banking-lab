package dev.kang.rabbitlab.fraud.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

class FraudMessagingConfigurationTest {

    @Test
    void declaresMainQueueAndDeadLetterResources() {
        Declarables declarables = new FraudMessagingConfiguration().fraudTopology();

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
                .containsExactlyInAnyOrder(FraudTopology.BANKING_EVENTS_EXCHANGE, FraudTopology.BANKING_DEAD_LETTER_EXCHANGE);
        assertThat(queues).extracting(Queue::getName)
                .containsExactlyInAnyOrder(FraudTopology.TRANSFER_REQUESTED_QUEUE, FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_QUEUE);

        Queue mainQueue = queues.stream()
                .filter(queue -> queue.getName().equals(FraudTopology.TRANSFER_REQUESTED_QUEUE))
                .findFirst()
                .orElseThrow();
        assertThat(mainQueue.getArguments())
                .containsEntry("x-dead-letter-exchange", FraudTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .containsEntry("x-dead-letter-routing-key", FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_ROUTING_KEY);

        assertThat(bindings).anySatisfy(binding -> {
            assertThat(binding.getExchange()).isEqualTo(FraudTopology.BANKING_EVENTS_EXCHANGE);
            assertThat(binding.getDestination()).isEqualTo(FraudTopology.TRANSFER_REQUESTED_QUEUE);
            assertThat(binding.getRoutingKey()).isEqualTo(FraudTopology.TRANSFER_REQUESTED_ROUTING_KEY);
        });
        assertThat(bindings).anySatisfy(binding -> {
            assertThat(binding.getExchange()).isEqualTo(FraudTopology.BANKING_DEAD_LETTER_EXCHANGE);
            assertThat(binding.getDestination()).isEqualTo(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_QUEUE);
            assertThat(binding.getRoutingKey()).isEqualTo(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_ROUTING_KEY);
        });
    }
}
