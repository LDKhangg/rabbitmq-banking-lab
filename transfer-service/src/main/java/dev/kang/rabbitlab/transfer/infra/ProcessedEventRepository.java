package dev.kang.rabbitlab.transfer.infra;

import java.util.UUID;

public interface ProcessedEventRepository {

    boolean markProcessed(UUID eventId);
}
