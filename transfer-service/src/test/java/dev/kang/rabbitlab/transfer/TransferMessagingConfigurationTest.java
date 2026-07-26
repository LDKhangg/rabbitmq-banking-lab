package dev.kang.rabbitlab.transfer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Queue;

class TransferMessagingConfigurationTest {

    @Test
    void declaresDeadLetterQueueForTransferStatusMessages() {
        var declarables = new TransferMessagingConfiguration().transferTopology();
        var queue = declarables.getDeclarables().stream()
                .filter(Queue.class::isInstance)
                .map(Queue.class::cast)
                .filter(candidate -> TransferTopology.TRANSFER_STATUS_QUEUE.equals(candidate.getName()))
                .findFirst()
                .orElseThrow();

        assertThat(queue.getArguments())
                .containsEntry("x-dead-letter-exchange", TransferTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .containsEntry("x-dead-letter-routing-key", TransferTopology.TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY);
    }
}
