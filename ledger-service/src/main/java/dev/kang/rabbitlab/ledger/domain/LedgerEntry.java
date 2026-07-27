package dev.kang.rabbitlab.ledger.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record LedgerEntry(
        UUID transferId,
        UUID accountId,
        BigDecimal amount,
        String currency,
        LedgerEntryType type
) {
}
