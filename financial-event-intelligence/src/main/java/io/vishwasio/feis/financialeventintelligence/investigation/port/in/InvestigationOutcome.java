package io.vishwasio.feis.financialeventintelligence.investigation.port.in;

import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;

import java.util.Objects;

public record InvestigationOutcome(InvestigationSnapshot snapshot, String report) {

    public InvestigationOutcome {
        Objects.requireNonNull(snapshot, "snapshot must not be null");
        Objects.requireNonNull(report, "report must not be null");
    }
}
