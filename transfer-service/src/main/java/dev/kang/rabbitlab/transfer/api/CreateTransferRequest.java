package dev.kang.rabbitlab.transfer.api;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateTransferRequest(
        UUID sourceAccountId,
        UUID destinationAccountId,
        BigDecimal amount,
        String currency
) {
}
