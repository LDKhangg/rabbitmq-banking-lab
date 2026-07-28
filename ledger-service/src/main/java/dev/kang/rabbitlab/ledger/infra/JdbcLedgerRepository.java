package dev.kang.rabbitlab.ledger.infra;

import dev.kang.rabbitlab.ledger.domain.LedgerEntry;
import dev.kang.rabbitlab.ledger.domain.LedgerEntryType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcLedgerRepository implements LedgerRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcLedgerRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public LedgerEntry save(LedgerEntry entry) {
        jdbcTemplate.update(
                """
                insert into ledger_entries (transfer_id, account_id, amount, currency, type)
                values (:transferId, :accountId, :amount, :currency, :type)
                """,
                new MapSqlParameterSource()
                        .addValue("transferId", entry.transferId())
                        .addValue("accountId", entry.accountId())
                        .addValue("amount", entry.amount())
                        .addValue("currency", entry.currency())
                        .addValue("type", entry.type().name())
        );
        return entry;
    }

    @Override
    public List<LedgerEntry> findAll() {
        return jdbcTemplate.query(
                "select transfer_id, account_id, amount, currency, type from ledger_entries order by id",
                (ResultSet resultSet, int rowNum) -> readEntry(resultSet)
        );
    }

    private LedgerEntry readEntry(ResultSet resultSet) throws SQLException {
        return new LedgerEntry(
                resultSet.getObject("transfer_id", java.util.UUID.class),
                resultSet.getObject("account_id", java.util.UUID.class),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("currency"),
                LedgerEntryType.valueOf(resultSet.getString("type"))
        );
    }
}
