package dev.kang.rabbitlab.fraud;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class FraudAssessmentService {

    private static final BigDecimal THRESHOLD = new BigDecimal("10000");

    private final ProcessedEventRepository processedEventRepository;
    private final FraudDecisionPublisher publisher;
    private final Clock clock;

    @Autowired
    public FraudAssessmentService(ProcessedEventRepository processedEventRepository, FraudDecisionPublisher publisher) {
        this(processedEventRepository, publisher, Clock.systemUTC());
    }

    FraudAssessmentService(ProcessedEventRepository processedEventRepository, FraudDecisionPublisher publisher, Clock clock) {
        this.processedEventRepository = processedEventRepository;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Transactional
    public void assess(EventEnvelope<TransferRequestedPayload> event) {
        if (!processedEventRepository.markProcessed(event.eventId())) {
            return;
        }

        boolean approved = event.payload().amount().compareTo(THRESHOLD) <= 0;
        publisher.publish(new EventEnvelope<>(
                event.eventId(),
                event.correlationId(),
                clock.instant(),
                approved ? BankingEventTypes.TRANSFER_APPROVED : BankingEventTypes.TRANSFER_REJECTED,
                1,
                new TransferDecisionPayload(
                        event.payload().transferId(),
                        event.payload().sourceAccountId(),
                        event.payload().destinationAccountId(),
                        event.payload().amount(),
                        event.payload().currency()
                )
        ));
    }
}
