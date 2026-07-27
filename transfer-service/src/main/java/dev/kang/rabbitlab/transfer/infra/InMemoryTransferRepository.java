package dev.kang.rabbitlab.transfer.infra;

import dev.kang.rabbitlab.transfer.domain.Transfer;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryTransferRepository implements TransferRepository {

    private final Map<UUID, Transfer> transfers = new ConcurrentHashMap<>();

    @Override
    public Transfer save(Transfer transfer) {
        transfers.put(transfer.transferId(), transfer);
        return transfer;
    }

    @Override
    public Optional<Transfer> findById(UUID transferId) {
        return Optional.ofNullable(transfers.get(transferId));
    }

    @Override
    public Transfer updateStatus(UUID transferId, TransferStatus status) {
        return transfers.computeIfPresent(transferId, (id, transfer) -> new Transfer(
                transfer.transferId(),
                transfer.sourceAccountId(),
                transfer.destinationAccountId(),
                transfer.amount(),
                transfer.currency(),
                status
        ));
    }
}
