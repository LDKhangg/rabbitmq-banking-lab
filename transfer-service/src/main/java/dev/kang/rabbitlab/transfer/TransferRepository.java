package dev.kang.rabbitlab.transfer;

import java.util.Optional;
import java.util.UUID;

public interface TransferRepository {

    Transfer save(Transfer transfer);

    Optional<Transfer> findById(UUID transferId);

    Transfer updateStatus(UUID transferId, TransferStatus status);
}
