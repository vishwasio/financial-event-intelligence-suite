package io.vishwasio.feis.financialeventintelligence.investigation.port.in;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;

public interface ConductInvestigationUseCase {

    InvestigationSnapshot conduct(ConductInvestigationCommand command);

    InvestigationSnapshot getSnapshot(InvestigationId investigationId);
}
