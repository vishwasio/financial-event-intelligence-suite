package io.vishwasio.feis.financialeventintelligence.investigation.port.in;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;

import java.util.Objects;

public record AskFollowUpQuestionCommand(InvestigationId investigationId, String question) {

    public AskFollowUpQuestionCommand {
        Objects.requireNonNull(investigationId, "investigationId must not be null");
        Objects.requireNonNull(question, "question must not be null");
        if (question.isBlank()) {
            throw new IllegalArgumentException("question must not be blank");
        }
    }
}
