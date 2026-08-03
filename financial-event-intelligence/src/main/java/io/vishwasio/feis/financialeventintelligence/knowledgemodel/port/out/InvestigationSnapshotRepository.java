package io.vishwasio.feis.financialeventintelligence.knowledgemodel.port.out;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;

import java.util.Optional;

public interface InvestigationSnapshotRepository {

    void save(InvestigationSnapshot snapshot);

    Optional<InvestigationSnapshot> findByInvestigationId(InvestigationId investigationId);
}
