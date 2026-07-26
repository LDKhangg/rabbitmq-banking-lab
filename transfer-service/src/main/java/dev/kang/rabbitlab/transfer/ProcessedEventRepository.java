package dev.kang.rabbitlab.transfer;

import java.util.UUID;

public interface ProcessedEventRepository {

    boolean markProcessed(UUID eventId);
}
