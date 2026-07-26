package dev.kang.rabbitlab.ledger;

import java.util.List;

public interface LedgerRepository {

    LedgerEntry save(LedgerEntry entry);

    List<LedgerEntry> findAll();
}
