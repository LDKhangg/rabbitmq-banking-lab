package dev.kang.rabbitlab.transfer.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.transfer.domain.Transfer;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.InMemoryTransferRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TransferStatusListenerTest {

    @Test
    void updatesTransferStatusForApprovedRejectedAndCompletedEvents() {
        var repository = new InMemoryTransferRepository();
        var transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        repository.save(new Transfer(
                transferId,
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD",
                TransferStatus.PENDING
        ));
        var listener = new TransferStatusListener(repository);

        listener.onMessage(statusEvent(transferId, BankingEventTypes.TRANSFER_APPROVED, "2026-07-26T00:00:00Z"));
        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.APPROVED));

        listener.onMessage(statusEvent(transferId, BankingEventTypes.TRANSFER_COMPLETED, "2026-07-26T00:00:01Z"));
        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.COMPLETED));

        listener.onMessage(statusEvent(transferId, BankingEventTypes.TRANSFER_REJECTED, "2026-07-26T00:00:02Z"));
        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.REJECTED));
    }

    private EventEnvelope<?> statusEvent(UUID transferId, String eventType, String instant) {
        return new EventEnvelope<>(
                UUID.randomUUID(),
                transferId,
                Instant.parse(instant),
                eventType,
                1,
                java.util.Map.of("transferId", transferId)
        );
    }
}
