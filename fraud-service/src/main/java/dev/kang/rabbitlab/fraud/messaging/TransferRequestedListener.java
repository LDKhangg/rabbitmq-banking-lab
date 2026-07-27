package dev.kang.rabbitlab.fraud.messaging;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import dev.kang.rabbitlab.fraud.application.FraudAssessmentService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class TransferRequestedListener {

    private final FraudAssessmentService service;

    public TransferRequestedListener(FraudAssessmentService service) {
        this.service = service;
    }

    @RabbitListener(queues = FraudTopology.TRANSFER_REQUESTED_QUEUE)
    public void onMessage(EventEnvelope<TransferRequestedPayload> event, Message message, Channel channel) throws IOException {
           service.assess(event);
           long deliveryTag = message.getMessageProperties().getDeliveryTag();
           channel.basicAck(deliveryTag,false);
    }
}
