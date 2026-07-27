package dev.kang.rabbitlab.ledger.infra;

import dev.kang.rabbitlab.ledger.domain.LedgerEntry;
import java.util.List;

public interface LedgerRepository {

    LedgerEntry save(LedgerEntry entry);

    List<LedgerEntry> findAll();
}
