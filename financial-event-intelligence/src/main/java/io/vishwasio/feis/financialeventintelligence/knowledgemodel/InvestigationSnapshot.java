package io.vishwasio.feis.financialeventintelligence.knowledgemodel;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;

import java.time.Instant;
import java.util.Objects;

/**
 * An immutable, completed investigation result, tied to its
 * Investigation. Future AI conversations always reference this
 * snapshot rather than re-running analysis, guaranteeing
 * reproducibility.
 */
public record InvestigationSnapshot(InvestigationId investigationId, KnowledgeModel knowledgeModel,
                                    Instant createdAt) {

    public InvestigationSnapshot {
        Objects.requireNonNull(investigationId, "investigationId must not be null");
        Objects.requireNonNull(knowledgeModel, "knowledgeModel must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static InvestigationSnapshot create(InvestigationId investigationId, KnowledgeModel knowledgeModel) {
        return new InvestigationSnapshot(investigationId, knowledgeModel, Instant.now());
    }
}
