package io.vishwasio.feis.financialeventintelligence.investigation.adapter.out.memory;

import io.vishwasio.feis.financialeventintelligence.investigation.Investigation;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.investigation.port.out.InvestigationRepository;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory InvestigationRepository. Deliberate simplification for
 * this milestone — Postgres-backed persistence for FEI's own tables
 * is a deferred follow-up requiring FEI to own and migrate its own
 * schema, separate from the evidence tables it reads read-only.
 */
@Component
public class InMemoryInvestigationRepository implements InvestigationRepository {

    private final Map<InvestigationId, Investigation> store = new ConcurrentHashMap<>();

    @Override
    public void save(Investigation investigation) {
        store.put(investigation.id(), investigation);
    }

    @Override
    public Optional<Investigation> findById(InvestigationId id) {
        return Optional.ofNullable(store.get(id));
    }
}
