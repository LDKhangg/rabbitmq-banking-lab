package dev.kang.rabbitlab.fraud.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import dev.kang.rabbitlab.fraud.messaging.FraudDecisionPublisher;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FraudAssessmentServiceTest {

    @Test
    void approvesTransfersAtOrBelowThreshold() {
        var published = new ArrayList<EventEnvelope<TransferDecisionPayload>>();
        var service = new FraudAssessmentService(published::add, Clock.fixed(Instant.parse("2026-07-26T00:00:00Z"), ZoneOffset.UTC));

        service.assess(request(new BigDecimal("10000")));

        assertThat(published).hasSize(1);
        assertThat(published.getFirst().eventType()).isEqualTo(BankingEventTypes.TRANSFER_APPROVED);
        assertThat(published.getFirst().eventId()).isNotEqualTo(published.getFirst().correlationId());
    }

    @Test
    void rejectsTransfersAboveThreshold() {
        var published = new ArrayList<EventEnvelope<TransferDecisionPayload>>();
        var service = new FraudAssessmentService(published::add, Clock.fixed(Instant.parse("2026-07-26T00:00:00Z"), ZoneOffset.UTC));

        service.assess(request(new BigDecimal("10000.01")));

        assertThat(published).hasSize(1);
        assertThat(published.getFirst().eventType()).isEqualTo(BankingEventTypes.TRANSFER_REJECTED);
        assertThat(published.getFirst().eventId()).isNotEqualTo(published.getFirst().correlationId());
    }

    @Test
    void publishesOnlyOneDecisionWhenTheSameEventIsDeliveredTwice() {
        var published = new ArrayList<EventEnvelope<TransferDecisionPayload>>();
        var service = new FraudAssessmentService(published::add, Clock.fixed(Instant.parse("2026-07-26T00:00:00Z"), ZoneOffset.UTC));
        var event = request(new BigDecimal("10000"));

        service.assess(event);
        service.assess(event);

        assertThat(published).hasSize(1);
    }

    private EventEnvelope<TransferRequestedPayload> request(BigDecimal amount) {
        UUID transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        return new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_REQUESTED,
                1,
                new TransferRequestedPayload(
                        transferId,
                        UUID.fromString("33333333-3333-3333-3333-333333333333"),
                        UUID.fromString("44444444-4444-4444-4444-444444444444"),
                        amount,
                        "USD"
                )
        );
    }
}
