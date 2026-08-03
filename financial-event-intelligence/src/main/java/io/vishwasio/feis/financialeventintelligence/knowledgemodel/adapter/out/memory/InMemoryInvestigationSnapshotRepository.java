package io.vishwasio.feis.financialeventintelligence.knowledgemodel.adapter.out.memory;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.port.out.InvestigationSnapshotRepository;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryInvestigationSnapshotRepository implements InvestigationSnapshotRepository {

    private final Map<InvestigationId, InvestigationSnapshot> store = new ConcurrentHashMap<>();

    @Override
    public void save(InvestigationSnapshot snapshot) {
        store.put(snapshot.investigationId(), snapshot);
    }

    @Override
    public Optional<InvestigationSnapshot> findByInvestigationId(InvestigationId investigationId) {
        return Optional.ofNullable(store.get(investigationId));
    }
}
