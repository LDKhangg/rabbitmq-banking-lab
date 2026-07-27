package dev.kang.rabbitlab.contracts;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;

class EventEnvelopeJsonLabTest {

    @Test
    void roundTripsEnvelopeAndPayload() throws Exception {
        var mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();
        var payload = new TransferRequestedPayload(
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                UUID.fromString("55555555-5555-5555-5555-555555555555"),
                new BigDecimal("125.50"),
                "USD"
        );
        var envelope = new EventEnvelope<>(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_REQUESTED,
                1,
                payload
        );

        String json = mapper.writeValueAsString(envelope);
        EventEnvelope<TransferRequestedPayload> roundTripped = mapper.readValue(json, new TypeReference<>() {});

        assertThat(roundTripped.eventId()).isEqualTo(envelope.eventId());
        assertThat(roundTripped.correlationId()).isEqualTo(envelope.correlationId());
        assertThat(roundTripped.payload().amount()).isEqualTo(new BigDecimal("125.50"));
    }
}
