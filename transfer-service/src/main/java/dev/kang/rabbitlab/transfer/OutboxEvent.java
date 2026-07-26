package dev.kang.rabbitlab.transfer;

import java.util.UUID;

public record OutboxEvent(
        UUID outboxId,
        UUID aggregateId,
        String exchangeName,
        String routingKey,
        String payloadJson
) {
}
