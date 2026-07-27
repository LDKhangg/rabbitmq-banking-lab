package dev.kang.rabbitlab.transfer.api;

import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import java.util.UUID;

public record TransferResponse(
        UUID transferId,
        TransferStatus status
) {
}
