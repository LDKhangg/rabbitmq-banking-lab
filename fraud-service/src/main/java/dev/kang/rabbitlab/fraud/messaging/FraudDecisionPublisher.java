package dev.kang.rabbitlab.fraud.messaging;

import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;

@FunctionalInterface
public interface FraudDecisionPublisher {

    void publish(EventEnvelope<TransferDecisionPayload> event);
}
