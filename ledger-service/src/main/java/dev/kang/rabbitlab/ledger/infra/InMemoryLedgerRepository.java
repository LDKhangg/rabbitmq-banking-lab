package dev.kang.rabbitlab.ledger.infra;

import dev.kang.rabbitlab.ledger.domain.LedgerEntry;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLedgerRepository implements LedgerRepository {

    private final List<LedgerEntry> entries = new ArrayList<>();

    @Override
    public LedgerEntry save(LedgerEntry entry) {
        entries.add(entry);
        return entry;
    }

    @Override
    public List<LedgerEntry> findAll() {
        return List.copyOf(entries);
    }
}
