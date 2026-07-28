package dev.kang.rabbitlab.transfer.infra;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository {

    void save(UUID aggregateId, String exchangeName, String routingKey, String payloadJson);

    List<OutboxEvent> lockUnpublished(int limit);

    void markPublished(UUID outboxId);
}
