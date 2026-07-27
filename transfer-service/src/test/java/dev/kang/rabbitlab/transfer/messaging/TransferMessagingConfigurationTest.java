package dev.kang.rabbitlab.transfer.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

class TransferMessagingConfigurationTest {

    @Test
    void declaresStatusQueueAndDeadLetterResources() {
        Declarables declarables = new TransferMessagingConfiguration().transferTopology();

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
                .containsExactlyInAnyOrder(TransferTopology.BANKING_EVENTS_EXCHANGE, TransferTopology.BANKING_DEAD_LETTER_EXCHANGE);
        assertThat(queues).extracting(Queue::getName)
                .containsExactlyInAnyOrder(TransferTopology.TRANSFER_STATUS_QUEUE, TransferTopology.TRANSFER_STATUS_DEAD_LETTER_QUEUE);

        Queue mainQueue = queues.stream()
                .filter(queue -> queue.getName().equals(TransferTopology.TRANSFER_STATUS_QUEUE))
                .findFirst()
                .orElseThrow();
        assertThat(mainQueue.getArguments())
                .containsEntry("x-dead-letter-exchange", TransferTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .containsEntry("x-dead-letter-routing-key", TransferTopology.TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY);

        assertThat(bindings).filteredOn(binding -> binding.getDestination().equals(TransferTopology.TRANSFER_STATUS_QUEUE))
                .extracting(Binding::getRoutingKey)
                .containsExactlyInAnyOrder(
                        TransferTopology.TRANSFER_APPROVED_ROUTING_KEY,
                        TransferTopology.TRANSFER_REJECTED_ROUTING_KEY,
                        TransferTopology.TRANSFER_COMPLETED_ROUTING_KEY
                );
        assertThat(bindings).anySatisfy(binding -> {
            assertThat(binding.getExchange()).isEqualTo(TransferTopology.BANKING_DEAD_LETTER_EXCHANGE);
            assertThat(binding.getDestination()).isEqualTo(TransferTopology.TRANSFER_STATUS_DEAD_LETTER_QUEUE);
            assertThat(binding.getRoutingKey()).isEqualTo(TransferTopology.TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY);
        });
    }
}
