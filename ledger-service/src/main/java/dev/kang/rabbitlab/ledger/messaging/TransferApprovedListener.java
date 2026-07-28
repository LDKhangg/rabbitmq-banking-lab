package dev.kang.rabbitlab.ledger.messaging;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.ledger.application.LedgerService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class TransferApprovedListener {

    private final LedgerService service;

    public TransferApprovedListener(LedgerService service) {
        this.service = service;
    }

    @RabbitListener(queues = LedgerTopology.TRANSFER_APPROVED_QUEUE)
    public void onMessage(EventEnvelope<?> event, Message message, Channel channel) throws IOException {

        service.handle(event);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        channel.basicAck(deliveryTag,false);
    }
}
