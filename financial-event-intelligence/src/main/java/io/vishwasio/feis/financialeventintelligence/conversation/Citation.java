package io.vishwasio.feis.financialeventintelligence.conversation;

import io.vishwasio.feis.financialeventintelligence.knowledgemodel.EvidenceReference;

import java.util.Objects;

/**
 * Links a Message back to a specific piece of evidence via its
 * KnowledgeModel reference — every AI response should reference
 * supporting evidence per spec.
 */
public record Citation(EvidenceReference evidenceReference) {

    public Citation {
        Objects.requireNonNull(evidenceReference, "evidenceReference must not be null");
    }
}
