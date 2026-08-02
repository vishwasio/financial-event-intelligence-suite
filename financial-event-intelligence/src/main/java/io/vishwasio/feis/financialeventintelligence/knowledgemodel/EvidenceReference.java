package io.vishwasio.feis.financialeventintelligence.knowledgemodel;

import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceId;

import java.util.Objects;

/**
 * A lightweight pointer to a piece of evidence, letting AI cite
 * supporting evidence without the KnowledgeModel re-exposing full
 * evidence objects or raw infrastructure details.
 */
public record EvidenceReference(EvidenceId evidenceId, String description) {

    public EvidenceReference {
        Objects.requireNonNull(evidenceId, "evidenceId must not be null");
        Objects.requireNonNull(description, "description must not be null");
    }

    public static EvidenceReference of(Evidence evidence, String description) {
        return new EvidenceReference(evidence.id(), description);
    }
}
