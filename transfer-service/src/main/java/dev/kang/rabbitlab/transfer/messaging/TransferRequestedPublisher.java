package dev.kang.rabbitlab.transfer.messaging;

import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;

@FunctionalInterface
public interface TransferRequestedPublisher {

    void publish(EventEnvelope<TransferRequestedPayload> event);
}
