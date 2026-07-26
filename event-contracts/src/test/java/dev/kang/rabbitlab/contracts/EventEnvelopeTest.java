package dev.kang.rabbitlab.contracts;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EventEnvelopeTest {

    @Test
    void exposesAllEnvelopeFields() {
        UUID eventId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID correlationId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        Instant occurredAt = Instant.parse("2026-07-26T00:00:00Z");
        var payload = new TransferRequestedPayload(
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                UUID.fromString("55555555-5555-5555-5555-555555555555"),
                new BigDecimal("125.50"),
                "USD"
        );

        var envelope = new EventEnvelope<>(eventId, correlationId, occurredAt, "transfer.requested", 1, payload);

        assertThat(envelope.eventId()).isEqualTo(eventId);
        assertThat(envelope.correlationId()).isEqualTo(correlationId);
        assertThat(envelope.occurredAt()).isEqualTo(occurredAt);
        assertThat(envelope.eventType()).isEqualTo("transfer.requested");
        assertThat(envelope.schemaVersion()).isEqualTo(1);
        assertThat(envelope.payload()).isEqualTo(payload);
    }
}
