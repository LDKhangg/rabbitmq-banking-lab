package dev.kang.rabbitlab.ledger.infra;

import java.util.UUID;

public interface ProcessedEventRepository {

    boolean markProcessed(UUID eventId);
}
