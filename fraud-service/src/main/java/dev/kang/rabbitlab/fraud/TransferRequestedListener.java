package dev.kang.rabbitlab.fraud;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import java.io.IOException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferRequestedListener {

    private final FraudAssessmentService service;

    public TransferRequestedListener(FraudAssessmentService service) {
        this.service = service;
    }

    @RabbitListener(queues = FraudTopology.TRANSFER_REQUESTED_QUEUE)
    public void onMessage(EventEnvelope<TransferRequestedPayload> event, Message message, Channel channel) throws IOException {
        service.assess(event);
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}
