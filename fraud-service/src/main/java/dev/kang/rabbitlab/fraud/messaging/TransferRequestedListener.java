package dev.kang.rabbitlab.fraud.messaging;

import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import dev.kang.rabbitlab.fraud.application.FraudAssessmentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferRequestedListener {

    private final FraudAssessmentService service;

    public TransferRequestedListener(FraudAssessmentService service) {
        this.service = service;
    }

    @RabbitListener(queues = FraudTopology.TRANSFER_REQUESTED_QUEUE)
    public void onMessage(EventEnvelope<TransferRequestedPayload> event) {
        service.assess(event);
    }
}
