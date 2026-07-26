package dev.kang.rabbitlab.contracts;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferCompletedPayload(
        UUID transferId,
        UUID sourceAccountId,
        UUID destinationAccountId,
        BigDecimal amount,
        String currency
) {
}
