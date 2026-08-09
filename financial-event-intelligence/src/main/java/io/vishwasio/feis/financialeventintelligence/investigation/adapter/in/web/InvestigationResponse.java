package io.vishwasio.feis.financialeventintelligence.investigation.adapter.in.web;

import io.vishwasio.feis.financialeventintelligence.investigation.port.in.InvestigationOutcome;

public record InvestigationResponse(String investigationId, String summary, String verdict, String report) {

    public static InvestigationResponse from(InvestigationOutcome outcome) {
        return new InvestigationResponse(
            outcome.snapshot().investigationId().value().toString(),
            outcome.snapshot().knowledgeModel().summary(),
            outcome.snapshot().knowledgeModel().verdict().outcome().name(),
            outcome.report());
    }
}
