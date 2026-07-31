package io.vishwasio.feis.financialeventintelligence.evidence;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The complete, immutable set of evidence collected for one
 * investigation subject. Built once during Evidence Collection and
 * never modified afterward.
 */
public final class EvidenceGraph {

    private final List<Evidence> evidence;

    private EvidenceGraph(List<Evidence> evidence) {
        this.evidence = List.copyOf(evidence);
    }

    public static EvidenceGraph of(List<Evidence> evidence) {
        Objects.requireNonNull(evidence, "evidence must not be null");
        return new EvidenceGraph(evidence);
    }

    public List<Evidence> all() {
        return Collections.unmodifiableList(evidence);
    }

    public boolean isEmpty() {
        return evidence.isEmpty();
    }

    public int size() {
        return evidence.size();
    }
}
