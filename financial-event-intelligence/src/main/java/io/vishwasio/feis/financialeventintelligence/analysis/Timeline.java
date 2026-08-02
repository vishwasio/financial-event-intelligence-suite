package io.vishwasio.feis.financialeventintelligence.analysis;

import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;

import java.util.Comparator;
import java.util.List;

/**
 * All evidence for a subject, ordered chronologically.
 */
public final class Timeline {

    private final List<Evidence> orderedEvidence;

    private Timeline(List<Evidence> orderedEvidence) {
        this.orderedEvidence = orderedEvidence;
    }

    public static Timeline from(EvidenceGraph graph) {
        List<Evidence> sorted = graph.all().stream()
            .sorted(Comparator.comparing(Evidence::occurredAt))
            .toList();
        return new Timeline(sorted);
    }

    public List<Evidence> chronological() {
        return orderedEvidence;
    }
}
