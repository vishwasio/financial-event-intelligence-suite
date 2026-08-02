package io.vishwasio.feis.financialeventintelligence.analysis;

import java.util.List;
import java.util.Objects;

public record AnalysisResult(Timeline timeline, List<Finding> findings, List<Fact> facts, Verdict verdict) {

    public AnalysisResult {
        Objects.requireNonNull(timeline, "timeline must not be null");
        Objects.requireNonNull(findings, "findings must not be null");
        Objects.requireNonNull(facts, "facts must not be null");
        Objects.requireNonNull(verdict, "verdict must not be null");
        findings = List.copyOf(findings);
        facts = List.copyOf(facts);
    }
}
