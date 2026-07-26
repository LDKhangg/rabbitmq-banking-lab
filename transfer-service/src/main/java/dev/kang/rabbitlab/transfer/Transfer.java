package dev.kang.rabbitlab.transfer;

import java.math.BigDecimal;
import java.util.UUID;

public record Transfer(
        UUID transferId,
        UUID sourceAccountId,
        UUID destinationAccountId,
        BigDecimal amount,
        String currency,
        TransferStatus status
) {
}
