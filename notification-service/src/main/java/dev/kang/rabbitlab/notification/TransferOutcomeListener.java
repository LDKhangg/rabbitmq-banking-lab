package dev.kang.rabbitlab.notification;

import dev.kang.rabbitlab.contracts.EventEnvelope;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferOutcomeListener {

    private final NotificationService service;

    public TransferOutcomeListener(NotificationService service) {
        this.service = service;
    }

    @RabbitListener(queues = NotificationTopology.OUTCOME_QUEUE)
    public void onMessage(EventEnvelope<?> event) {
        service.handle(event);
    }
}
