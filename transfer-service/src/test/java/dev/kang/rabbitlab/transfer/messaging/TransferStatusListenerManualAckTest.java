package dev.kang.rabbitlab.transfer.messaging;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.TransferRepository;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

class TransferStatusListenerManualAckTest {

    @Test
    void acknowledgesMessageAfterSuccessfulStatusUpdate() throws Exception {
        var repository = mock(TransferRepository.class);
        var listener = new TransferStatusListener(repository);
        var channel = mock(Channel.class);
        var transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        var event = statusEvent(transferId, BankingEventTypes.TRANSFER_APPROVED, "2026-07-26T00:00:00Z");
        var message = messageWithDeliveryTag(45L);

        invokeManualAckListener(listener, event, message, channel);

        verify(repository, times(1)).updateStatus(transferId, TransferStatus.APPROVED);
        verify(channel, times(1)).basicAck(45L, false);
    }

    @Test
    void doesNotAcknowledgeWhenStatusUpdateFails() {
        var repository = mock(TransferRepository.class);
        var listener = new TransferStatusListener(repository);
        var channel = mock(Channel.class);
        var transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        var event = statusEvent(transferId, BankingEventTypes.TRANSFER_APPROVED, "2026-07-26T00:00:00Z");
        var message = messageWithDeliveryTag(45L);

        doThrow(new RuntimeException("transfer store unavailable")).when(repository).updateStatus(transferId, TransferStatus.APPROVED);

        assertThatThrownBy(() -> invokeManualAckListener(listener, event, message, channel))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("transfer store unavailable");

        verify(repository, times(1)).updateStatus(transferId, TransferStatus.APPROVED);
        verifyNoInteractions(channel);
    }

    private void invokeManualAckListener(
            TransferStatusListener listener,
            EventEnvelope<?> event,
            Message message,
            Channel channel
    ) throws Exception {
        try {
            var method = TransferStatusListener.class.getMethod(
                    "onMessage",
                    EventEnvelope.class,
                    Message.class,
                    Channel.class
            );
            method.invoke(listener, event, message, channel);
        } catch (NoSuchMethodException ex) {
            fail("TransferStatusListener must expose onMessage(EventEnvelope<?>, Message, Channel) for manual ack");
        } catch (InvocationTargetException ex) {
            var cause = ex.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof IOException ioException) {
                throw ioException;
            }
            if (cause instanceof Exception exception) {
                throw exception;
            }
            throw ex;
        }
    }

    private Message messageWithDeliveryTag(long deliveryTag) {
        var properties = new MessageProperties();
        properties.setDeliveryTag(deliveryTag);
        return new Message(new byte[0], properties);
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
