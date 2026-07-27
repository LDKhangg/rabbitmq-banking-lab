package dev.kang.rabbitlab.ledger.messaging;

import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.ledger.application.LedgerService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferApprovedListener {

    private final LedgerService service;

    public TransferApprovedListener(LedgerService service) {
        this.service = service;
    }

    @RabbitListener(queues = LedgerTopology.TRANSFER_APPROVED_QUEUE)
    public void onMessage(EventEnvelope<?> event) {
        service.handle(event);
    }
}
