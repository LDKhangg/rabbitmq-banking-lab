package dev.kang.rabbitlab.ledger;

import dev.kang.rabbitlab.contracts.EventEnvelope;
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
