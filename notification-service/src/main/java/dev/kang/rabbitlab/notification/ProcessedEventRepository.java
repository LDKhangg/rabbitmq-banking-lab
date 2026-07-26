package dev.kang.rabbitlab.notification;

import java.util.UUID;

public interface ProcessedEventRepository {

    boolean markProcessed(UUID eventId);
}
