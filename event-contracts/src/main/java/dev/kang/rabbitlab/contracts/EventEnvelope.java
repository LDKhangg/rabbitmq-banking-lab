package dev.kang.rabbitlab.contracts;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        UUID eventId,
        UUID correlationId,
        Instant occurredAt,
        String eventType,
        int schemaVersion,
        T payload
) {
}
