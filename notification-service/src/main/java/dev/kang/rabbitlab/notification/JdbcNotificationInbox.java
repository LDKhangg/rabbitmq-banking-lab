package dev.kang.rabbitlab.notification;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcNotificationInbox implements NotificationInbox {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcNotificationInbox(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void add(String message) {
        jdbcTemplate.update("""
                insert into notifications (message)
                values (:message)
                """, new MapSqlParameterSource("message", message));
    }

    @Override
    public List<String> messages() {
        return jdbcTemplate.query("select message from notifications order by id", (ResultSet rs, int rowNum) -> readMessage(rs));
    }

    private String readMessage(ResultSet rs) throws SQLException {
        return rs.getString("message");
    }
}
