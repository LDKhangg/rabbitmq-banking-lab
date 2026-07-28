package dev.kang.rabbitlab.fraud.infra;

import java.util.UUID;

public interface ProcessedEventRepository {

    boolean markProcessed(UUID eventId);
}
