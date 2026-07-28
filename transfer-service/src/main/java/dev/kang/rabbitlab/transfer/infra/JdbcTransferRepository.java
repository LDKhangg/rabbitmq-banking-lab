package dev.kang.rabbitlab.transfer.infra;

import dev.kang.rabbitlab.transfer.domain.Transfer;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcTransferRepository implements TransferRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcTransferRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Transfer save(Transfer transfer) {
        jdbcTemplate.update(
                """
                insert into transfers (
                    transfer_id,
                    source_account_id,
                    destination_account_id,
                    amount,
                    currency,
                    status
                ) values (
                    :transferId,
                    :sourceAccountId,
                    :destinationAccountId,
                    :amount,
                    :currency,
                    :status
                )
                """,
                parameters(transfer)
        );
        return transfer;
    }

    @Override
    public Optional<Transfer> findById(UUID transferId) {
        return jdbcTemplate.query(
                """
                select transfer_id, source_account_id, destination_account_id, amount, currency, status
                from transfers
                where transfer_id = :transferId
                """,
                Map.of("transferId", transferId),
                (resultSet, rowNum) -> mapTransfer(resultSet)
        ).stream().findFirst();
    }

    @Override
    public Transfer updateStatus(UUID transferId, TransferStatus status) {
        jdbcTemplate.update(
                "update transfers set status = :status where transfer_id = :transferId",
                Map.of("transferId", transferId, "status", status.name())
        );
        return findById(transferId).orElseThrow();
    }

    private static MapSqlParameterSource parameters(Transfer transfer) {
        return new MapSqlParameterSource()
                .addValue("transferId", transfer.transferId())
                .addValue("sourceAccountId", transfer.sourceAccountId())
                .addValue("destinationAccountId", transfer.destinationAccountId())
                .addValue("amount", transfer.amount())
                .addValue("currency", transfer.currency())
                .addValue("status", transfer.status().name());
    }

    private static Transfer mapTransfer(ResultSet resultSet) throws SQLException {
        return new Transfer(
                resultSet.getObject("transfer_id", UUID.class),
                resultSet.getObject("source_account_id", UUID.class),
                resultSet.getObject("destination_account_id", UUID.class),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("currency"),
                TransferStatus.valueOf(resultSet.getString("status"))
        );
    }
}
