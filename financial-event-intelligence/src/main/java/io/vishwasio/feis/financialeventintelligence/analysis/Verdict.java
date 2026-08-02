package io.vishwasio.feis.financialeventintelligence.analysis;

import java.util.Objects;

public record Verdict(VerdictOutcome outcome, String explanation) {

    public Verdict {
        Objects.requireNonNull(outcome, "outcome must not be null");
        Objects.requireNonNull(explanation, "explanation must not be null");
    }
}
