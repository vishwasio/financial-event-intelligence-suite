package io.vishwasio.feis.financialeventintelligence.investigation.port.in;

import io.vishwasio.feis.financialeventintelligence.investigation.SubjectType;

import java.util.Objects;

public record ConductInvestigationCommand(SubjectType subjectType, String subjectReference) {

    public ConductInvestigationCommand {
        Objects.requireNonNull(subjectType, "subjectType must not be null");
        Objects.requireNonNull(subjectReference, "subjectReference must not be null");
        if (subjectReference.isBlank()) {
            throw new IllegalArgumentException("subjectReference must not be blank");
        }
    }
}
