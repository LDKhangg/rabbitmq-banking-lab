package dev.kang.rabbitlab.transfer.infra;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcOutboxEventRepository implements OutboxEventRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcOutboxEventRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(UUID aggregateId, String exchangeName, String routingKey, String payloadJson) {
        jdbcTemplate.update(
                """
                insert into outbox_events (
                    outbox_id,
                    aggregate_id,
                    exchange_name,
                    routing_key,
                    payload_json
                ) values (
                    :outboxId,
                    :aggregateId,
                    :exchangeName,
                    :routingKey,
                    :payloadJson
                )
                """,
                new MapSqlParameterSource()
                        .addValue("outboxId", UUID.randomUUID())
                        .addValue("aggregateId", aggregateId)
                        .addValue("exchangeName", exchangeName)
                        .addValue("routingKey", routingKey)
                        .addValue("payloadJson", payloadJson)
        );
    }

    @Override
    @Transactional
    public List<OutboxEvent> lockUnpublished(int limit) {
        return jdbcTemplate.query(
                """
                select outbox_id, aggregate_id, exchange_name, routing_key, payload_json
                from outbox_events
                where published_at is null
                order by created_at
                limit :limit
                for update skip locked
                """,
                Map.of("limit", limit),
                (resultSet, rowNum) -> mapOutboxEvent(resultSet)
        );
    }

    @Override
    public void markPublished(UUID outboxId) {
        jdbcTemplate.update(
                "update outbox_events set published_at = current_timestamp where outbox_id = :outboxId",
                Map.of("outboxId", outboxId)
        );
    }

    private static OutboxEvent mapOutboxEvent(ResultSet resultSet) throws SQLException {
        return new OutboxEvent(
                resultSet.getObject("outbox_id", UUID.class),
                resultSet.getObject("aggregate_id", UUID.class),
                resultSet.getString("exchange_name"),
                resultSet.getString("routing_key"),
                resultSet.getString("payload_json")
        );
    }
}
