package dev.kang.rabbitlab.transfer;

import static org.assertj.core.api.Assertions.assertThat;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

class TransferStatusListenerTest {

    @Test
    void updatesTransferStatusForApprovedRejectedAndCompletedEvents() throws Exception {
        var repository = new InMemoryTransferRepository();
        ProcessedEventRepository processedEvents = eventId -> true;
        var transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        repository.save(new Transfer(
                transferId,
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD",
                TransferStatus.PENDING
        ));
        var listener = new TransferStatusListener(processedEvents, repository);
        var channel = Mockito.mock(Channel.class);
        var message = new Message(new byte[0], new MessageProperties());

        listener.onMessage(new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_APPROVED,
                1,
                new Object()
        ), message, channel);

        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.APPROVED));

        listener.onMessage(new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222223"),
                transferId,
                Instant.parse("2026-07-26T00:00:01Z"),
                BankingEventTypes.TRANSFER_COMPLETED,
                1,
                new Object()
        ), message, channel);

        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.COMPLETED));
    }
}
