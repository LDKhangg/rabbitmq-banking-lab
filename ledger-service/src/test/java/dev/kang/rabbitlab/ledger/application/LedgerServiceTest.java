package dev.kang.rabbitlab.ledger.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import dev.kang.rabbitlab.ledger.infra.InMemoryLedgerRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LedgerServiceTest {

    @Test
    void recordsDebitAndCreditWhenTransferIsApproved() {
        var published = new ArrayList<EventEnvelope<?>>();
        var service = new LedgerService(new InMemoryLedgerRepository(), published::add, Clock.fixed(Instant.parse("2026-07-26T00:00:00Z"), ZoneOffset.UTC), new com.fasterxml.jackson.databind.ObjectMapper());

        service.handle(approvedTransfer());

        assertThat(service.ledgerEntries()).hasSize(2);
        assertThat(published).hasSize(1);
        assertThat(published.getFirst().eventType()).isEqualTo(BankingEventTypes.TRANSFER_COMPLETED);
        assertThat(published.getFirst().eventId()).isNotEqualTo(published.getFirst().correlationId());
    }

    @Test
    void appliesApprovedEventOnlyOnceWhenTheSameEventIsDeliveredTwice() {
        var published = new ArrayList<EventEnvelope<?>>();
        var service = new LedgerService(new InMemoryLedgerRepository(), published::add, Clock.fixed(Instant.parse("2026-07-26T00:00:00Z"), ZoneOffset.UTC), new com.fasterxml.jackson.databind.ObjectMapper());
        var event = approvedTransfer();

        service.handle(event);
        service.handle(event);

        assertThat(service.ledgerEntries()).hasSize(2);
        assertThat(published).hasSize(1);
    }

    private EventEnvelope<TransferDecisionPayload> approvedTransfer() {
        UUID transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        return new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_APPROVED,
                1,
                new TransferDecisionPayload(
                        transferId,
                        UUID.fromString("33333333-3333-3333-3333-333333333333"),
                        UUID.fromString("44444444-4444-4444-4444-444444444444"),
                        new BigDecimal("125.50"),
                        "USD"
                )
        );
    }
}
