package dev.kang.rabbitlab.transfer.application;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import dev.kang.rabbitlab.transfer.api.CreateTransferRequest;
import dev.kang.rabbitlab.transfer.api.TransferResponse;
import dev.kang.rabbitlab.transfer.domain.Transfer;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.TransferRepository;
import dev.kang.rabbitlab.transfer.messaging.TransferRequestedPublisher;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferApplicationService {

    private final TransferRepository repository;
    private final TransferRequestedPublisher publisher;
    private final Clock clock;

    @Autowired
    public TransferApplicationService(TransferRepository repository, TransferRequestedPublisher publisher) {
        this(repository, publisher, Clock.systemUTC());
    }

    TransferApplicationService(TransferRepository repository, TransferRequestedPublisher publisher, Clock clock) {
        this.repository = repository;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Transactional
    public TransferResponse create(CreateTransferRequest request) {
        UUID transferId = UUID.randomUUID();
        Transfer transfer = new Transfer(
                transferId,
                request.sourceAccountId(),
                request.destinationAccountId(),
                request.amount(),
                request.currency(),
                TransferStatus.PENDING
        );
        repository.save(transfer);

        publisher.publish(new EventEnvelope<>(
                UUID.randomUUID(),
                transferId,
                clock.instant(),
                BankingEventTypes.TRANSFER_REQUESTED,
                1,
                new TransferRequestedPayload(
                        transferId,
                        request.sourceAccountId(),
                        request.destinationAccountId(),
                        request.amount(),
                        request.currency()
                )
        ));

        return new TransferResponse(transferId, TransferStatus.PENDING);
    }
}
