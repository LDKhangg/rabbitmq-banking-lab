package dev.kang.rabbitlab.transfer;

import java.util.UUID;

public record TransferResponse(
        UUID transferId,
        TransferStatus status
) {
}
