package dev.kang.rabbitlab.transfer.messaging;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.TransferRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class TransferStatusListener {

    private final TransferRepository repository;

    public TransferStatusListener(TransferRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = TransferTopology.TRANSFER_STATUS_QUEUE)
    public void onMessage(EventEnvelope<?> event) {
        if (BankingEventTypes.TRANSFER_APPROVED.equals(event.eventType())) {
            repository.updateStatus(event.correlationId(), TransferStatus.APPROVED);
        } else if (BankingEventTypes.TRANSFER_REJECTED.equals(event.eventType())) {
            repository.updateStatus(event.correlationId(), TransferStatus.REJECTED);
        } else if (BankingEventTypes.TRANSFER_COMPLETED.equals(event.eventType())) {
            repository.updateStatus(event.correlationId(), TransferStatus.COMPLETED);
        }
    }
}
