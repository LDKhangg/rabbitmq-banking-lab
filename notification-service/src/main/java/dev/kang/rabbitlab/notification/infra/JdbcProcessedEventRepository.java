package dev.kang.rabbitlab.notification.infra;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcProcessedEventRepository implements ProcessedEventRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProcessedEventRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean markProcessed(UUID eventId) {
        return jdbcTemplate.update(
                """
                insert into processed_events (event_id, processed_at)
                values (:eventId, :processedAt)
                on conflict (event_id) do nothing
                """,
                Map.of(
                        "eventId", eventId,
                        "processedAt", Timestamp.from(Instant.now())
                )
        ) > 0;
    }
}
