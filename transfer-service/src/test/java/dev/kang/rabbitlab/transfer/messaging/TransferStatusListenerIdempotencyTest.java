package dev.kang.rabbitlab.transfer.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.transfer.domain.Transfer;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.TransferRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

class TransferStatusListenerIdempotencyTest {

    @Test
    void appliesTheSameStatusEventOnlyOnce() throws Exception {
        var repository = new CountingTransferRepository();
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
        var event = statusEvent(transferId, BankingEventTypes.TRANSFER_APPROVED);
        var channel = mock(Channel.class);
        var message = messageWithDeliveryTag(48L);

        listener.onMessage(event, message, channel);
        listener.onMessage(event, message, channel);

        assertThat(repository.updateCalls).isEqualTo(1);
        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.APPROVED));
    }

    private Message messageWithDeliveryTag(long deliveryTag) {
        var properties = new MessageProperties();
        properties.setDeliveryTag(deliveryTag);
        return new Message(new byte[0], properties);
    }

    private EventEnvelope<?> statusEvent(UUID transferId, String eventType) {
        return new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                eventType,
                1,
                java.util.Map.of("transferId", transferId)
        );
    }

    private static final class CountingTransferRepository implements TransferRepository {
        private Transfer transfer;
        private int updateCalls;

        @Override
        public Transfer save(Transfer transfer) {
            this.transfer = transfer;
            return transfer;
        }

        @Override
        public Optional<Transfer> findById(UUID transferId) {
            if (transfer != null && transfer.transferId().equals(transferId)) {
                return Optional.of(transfer);
            }
            return Optional.empty();
        }

        @Override
        public Transfer updateStatus(UUID transferId, TransferStatus status) {
            updateCalls++;
            transfer = new Transfer(
                    transfer.transferId(),
                    transfer.sourceAccountId(),
                    transfer.destinationAccountId(),
                    transfer.amount(),
                    transfer.currency(),
                    status
            );
            return transfer;
        }
    }
}
