package dev.kang.rabbitlab.ledger.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferCompletedPayload;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import dev.kang.rabbitlab.ledger.domain.LedgerEntry;
import dev.kang.rabbitlab.ledger.domain.LedgerEntryType;
import dev.kang.rabbitlab.ledger.infra.LedgerRepository;
import dev.kang.rabbitlab.ledger.infra.ProcessedEventRepository;
import dev.kang.rabbitlab.ledger.messaging.LedgerCompletedPublisher;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LedgerService {

    private final LedgerRepository repository;
    private final ProcessedEventRepository processedEventRepository;
    private final LedgerCompletedPublisher publisher;
    private final Clock clock;
    private final ObjectMapper objectMapper;

    @Autowired
    public LedgerService(LedgerRepository repository, ProcessedEventRepository processedEventRepository, LedgerCompletedPublisher publisher) {
        this(repository, processedEventRepository, publisher, Clock.systemUTC(), new ObjectMapper());
    }

    LedgerService(LedgerRepository repository, LedgerCompletedPublisher publisher, Clock clock, ObjectMapper objectMapper) {
        this(repository, eventId -> true, publisher, clock, objectMapper);
    }

    LedgerService(LedgerRepository repository, ProcessedEventRepository processedEventRepository, LedgerCompletedPublisher publisher, Clock clock, ObjectMapper objectMapper) {
        this.repository = repository;
        this.processedEventRepository = processedEventRepository;
        this.publisher = publisher;
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void handle(EventEnvelope<?> event) {
        if (!processedEventRepository.markProcessed(event.eventId())) {
            return;
        }

        TransferDecisionPayload payload = objectMapper.convertValue(event.payload(), TransferDecisionPayload.class);
        repository.save(new LedgerEntry(payload.transferId(), payload.sourceAccountId(), payload.amount().negate(), payload.currency(), LedgerEntryType.DEBIT));
        repository.save(new LedgerEntry(payload.transferId(), payload.destinationAccountId(), payload.amount(), payload.currency(), LedgerEntryType.CREDIT));
        publisher.publish(new EventEnvelope<>(
                UUID.randomUUID(),
                event.correlationId(),
                clock.instant(),
                BankingEventTypes.TRANSFER_COMPLETED,
                1,
                new TransferCompletedPayload(payload.transferId(), payload.sourceAccountId(), payload.destinationAccountId(), payload.amount(), payload.currency())
        ));
    }

    public java.util.List<LedgerEntry> ledgerEntries() {
        return repository.findAll();
    }
}
