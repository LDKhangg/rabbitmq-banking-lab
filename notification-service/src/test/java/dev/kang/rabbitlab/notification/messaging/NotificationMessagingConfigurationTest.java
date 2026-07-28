package dev.kang.rabbitlab.notification.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

class NotificationMessagingConfigurationTest {

    @Test
    void declaresOutcomeQueueAndDeadLetterResources() {
        Declarables declarables = new NotificationMessagingConfiguration().notificationTopology();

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
                .containsExactlyInAnyOrder(NotificationTopology.BANKING_EVENTS_EXCHANGE, NotificationTopology.BANKING_DEAD_LETTER_EXCHANGE);
        assertThat(queues).extracting(Queue::getName)
                .containsExactlyInAnyOrder(NotificationTopology.OUTCOME_QUEUE, NotificationTopology.OUTCOME_DEAD_LETTER_QUEUE);

        Queue mainQueue = queues.stream()
                .filter(queue -> queue.getName().equals(NotificationTopology.OUTCOME_QUEUE))
                .findFirst()
                .orElseThrow();
        assertThat(mainQueue.getArguments())
                .containsEntry("x-dead-letter-exchange", NotificationTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .containsEntry("x-dead-letter-routing-key", NotificationTopology.OUTCOME_DEAD_LETTER_ROUTING_KEY);

        assertThat(bindings).filteredOn(binding -> binding.getDestination().equals(NotificationTopology.OUTCOME_QUEUE))
                .extracting(Binding::getRoutingKey)
                .containsExactlyInAnyOrder(
                        NotificationTopology.TRANSFER_REJECTED_ROUTING_KEY,
                        NotificationTopology.TRANSFER_COMPLETED_ROUTING_KEY
                );
        assertThat(bindings).anySatisfy(binding -> {
            assertThat(binding.getExchange()).isEqualTo(NotificationTopology.BANKING_DEAD_LETTER_EXCHANGE);
            assertThat(binding.getDestination()).isEqualTo(NotificationTopology.OUTCOME_DEAD_LETTER_QUEUE);
            assertThat(binding.getRoutingKey()).isEqualTo(NotificationTopology.OUTCOME_DEAD_LETTER_ROUTING_KEY);
        });
    }
}
