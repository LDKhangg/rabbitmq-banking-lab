package dev.kang.rabbitlab.ledger.messaging;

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
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import dev.kang.rabbitlab.ledger.application.LedgerService;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

class TransferApprovedListenerTest {

    @Test
    void acknowledgesMessageAfterSuccessfulProcessing() throws Exception {
        var service = mock(LedgerService.class);
        var listener = new TransferApprovedListener(service);
        var channel = mock(Channel.class);
        var event = approvedTransfer();
        var message = messageWithDeliveryTag(43L);

        invokeManualAckListener(listener, event, message, channel);

        verify(service, times(1)).handle(event);
        verify(channel, times(1)).basicAck(43L, false);
    }

    @Test
    void doesNotAcknowledgeWhenProcessingFails() {
        var service = mock(LedgerService.class);
        var listener = new TransferApprovedListener(service);
        var channel = mock(Channel.class);
        var event = approvedTransfer();
        var message = messageWithDeliveryTag(43L);

        doThrow(new RuntimeException("ledger unavailable")).when(service).handle(event);

        assertThatThrownBy(() -> invokeManualAckListener(listener, event, message, channel))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("ledger unavailable");

        verify(service, times(1)).handle(event);
        verifyNoInteractions(channel);
    }

    private void invokeManualAckListener(
            TransferApprovedListener listener,
            EventEnvelope<TransferDecisionPayload> event,
            Message message,
            Channel channel
    ) throws Exception {
        try {
            var method = TransferApprovedListener.class.getMethod(
                    "onMessage",
                    EventEnvelope.class,
                    Message.class,
                    Channel.class
            );
            method.invoke(listener, event, message, channel);
        } catch (NoSuchMethodException ex) {
            fail("TransferApprovedListener must expose onMessage(EventEnvelope<?>, Message, Channel) for manual ack");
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
