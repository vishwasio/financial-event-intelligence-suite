package io.vishwasio.feis.financialeventintelligence.investigation.port.out;

import io.vishwasio.feis.financialeventintelligence.investigation.Investigation;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;

import java.util.Optional;

public interface InvestigationRepository {

    void save(Investigation investigation);

    Optional<Investigation> findById(InvestigationId id);
}
