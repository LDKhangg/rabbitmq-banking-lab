package dev.kang.rabbitlab.notification.messaging;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.notification.application.NotificationService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class TransferOutcomeListener {

    private final NotificationService service;

    public TransferOutcomeListener(NotificationService service) {
        this.service = service;
    }

    @RabbitListener(queues = NotificationTopology.OUTCOME_QUEUE)
    public void onMessage(EventEnvelope<?> event, Message message, Channel channel) throws IOException {
        service.handle(event);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        channel.basicAck(deliveryTag,false);
    }
}
