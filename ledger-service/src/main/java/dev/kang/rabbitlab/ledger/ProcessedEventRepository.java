package dev.kang.rabbitlab.ledger;

import java.util.UUID;

public interface ProcessedEventRepository {

    boolean markProcessed(UUID eventId);
}
