package dev.kang.rabbitlab.fraud.application;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import dev.kang.rabbitlab.fraud.messaging.FraudDecisionPublisher;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FraudAssessmentService {

    private static final BigDecimal THRESHOLD = new BigDecimal("10000");

    private final FraudDecisionPublisher publisher;
    private final Clock clock;

    @Autowired
    public FraudAssessmentService(FraudDecisionPublisher publisher) {
        this(publisher, Clock.systemUTC());
    }

    FraudAssessmentService(FraudDecisionPublisher publisher, Clock clock) {
        this.publisher = publisher;
        this.clock = clock;
    }

    public void assess(EventEnvelope<TransferRequestedPayload> event) {
        boolean approved = event.payload().amount().compareTo(THRESHOLD) <= 0;
        publisher.publish(new EventEnvelope<>(
                UUID.randomUUID(),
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
