package io.vishwasio.feis.financialeventintelligence.knowledgemodel;

import io.vishwasio.feis.financialeventintelligence.analysis.AnalysisResult;
import io.vishwasio.feis.financialeventintelligence.analysis.Fact;
import io.vishwasio.feis.financialeventintelligence.analysis.Finding;
import io.vishwasio.feis.financialeventintelligence.analysis.Timeline;
import io.vishwasio.feis.financialeventintelligence.analysis.Verdict;
import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;

import java.util.List;
import java.util.Objects;

/**
 * The AI-facing structure built from deterministic analysis. AI
 * consumes only this — never raw evidence or infrastructure directly.
 * Intentionally hides infrastructure complexity: evidence appears
 * only as lightweight {@link EvidenceReference}s, not full objects.
 */
public record KnowledgeModel(String summary, Timeline timeline, List<Finding> findings, List<Fact> facts,
                             Verdict verdict, List<EvidenceReference> evidenceReferences) {

    public KnowledgeModel {
        Objects.requireNonNull(summary, "summary must not be null");
        Objects.requireNonNull(timeline, "timeline must not be null");
        Objects.requireNonNull(findings, "findings must not be null");
        Objects.requireNonNull(facts, "facts must not be null");
        Objects.requireNonNull(verdict, "verdict must not be null");
        Objects.requireNonNull(evidenceReferences, "evidenceReferences must not be null");
        findings = List.copyOf(findings);
        facts = List.copyOf(facts);
        evidenceReferences = List.copyOf(evidenceReferences);
    }

    /**
     * Builds a KnowledgeModel from a completed AnalysisResult,
     * generating a deterministic plain-text summary from the verdict
     * and findings. No AI involved — AI-generated summaries are a
     * separate, later concern (Milestone 9).
     */
    public static KnowledgeModel from(AnalysisResult analysisResult, List<Evidence> sourceEvidence) {
        String summary = buildSummary(analysisResult);
        List<EvidenceReference> references = sourceEvidence.stream()
            .map(e -> EvidenceReference.of(e, e.getClass().getSimpleName()))
            .toList();

        return new KnowledgeModel(summary, analysisResult.timeline(), analysisResult.findings(),
            analysisResult.facts(), analysisResult.verdict(), references);
    }

    private static String buildSummary(AnalysisResult analysisResult) {
        return "%s: %s (%d finding(s), %d fact(s))".formatted(
            analysisResult.verdict().outcome(), analysisResult.verdict().explanation(),
            analysisResult.findings().size(), analysisResult.facts().size());
    }
}
