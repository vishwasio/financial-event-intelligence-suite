package io.vishwasio.feis.financialeventintelligence.investigation.adapter.in.web;

import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;

public record InvestigationResponse(String investigationId, String summary, String verdict) {

    public static InvestigationResponse from(InvestigationSnapshot snapshot) {
        return new InvestigationResponse(
            snapshot.investigationId().value().toString(),
            snapshot.knowledgeModel().summary(),
            snapshot.knowledgeModel().verdict().outcome().name());
    }
}
