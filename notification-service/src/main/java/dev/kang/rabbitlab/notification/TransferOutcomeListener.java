package dev.kang.rabbitlab.notification;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import java.io.IOException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferOutcomeListener {

    private final NotificationService service;

    public TransferOutcomeListener(NotificationService service) {
        this.service = service;
    }

    @RabbitListener(queues = NotificationTopology.OUTCOME_QUEUE)
    public void onMessage(EventEnvelope<?> event, Message message, Channel channel) throws IOException {
        service.handle(event);
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}
