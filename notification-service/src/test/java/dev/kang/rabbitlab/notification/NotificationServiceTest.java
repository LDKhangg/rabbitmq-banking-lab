package dev.kang.rabbitlab.notification;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {

    @Test
    void storesNotificationForRejectedTransfer() {
        var inbox = new InMemoryNotificationInbox();
        var service = new NotificationService(inbox, eventId -> true);

        service.handle(rejectedEvent());

        assertThat(inbox.messages()).hasSize(1);
        assertThat(inbox.messages().getFirst()).contains("REJECTED");
    }

    private EventEnvelope<TransferDecisionPayload> rejectedEvent() {
        UUID transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        return new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_REJECTED,
                1,
                new TransferDecisionPayload(
                        transferId,
                        UUID.fromString("33333333-3333-3333-3333-333333333333"),
                        UUID.fromString("44444444-4444-4444-4444-444444444444"),
                        new BigDecimal("20000"),
                        "USD"
                )
        );
    }
}
