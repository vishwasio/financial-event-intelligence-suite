package io.vishwasio.feis.financialeventintelligence.investigation.port.in;

import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;

public interface ConductInvestigationUseCase {

    InvestigationOutcome conduct(ConductInvestigationCommand command);

    InvestigationOutcome getSnapshot(InvestigationId investigationId);

    Message askFollowUp(AskFollowUpQuestionCommand command);
}
