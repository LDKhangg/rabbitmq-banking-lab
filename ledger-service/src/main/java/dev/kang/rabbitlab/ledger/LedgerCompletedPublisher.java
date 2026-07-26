package dev.kang.rabbitlab.ledger;

import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferCompletedPayload;

@FunctionalInterface
public interface LedgerCompletedPublisher {

    void publish(EventEnvelope<TransferCompletedPayload> event);
}
