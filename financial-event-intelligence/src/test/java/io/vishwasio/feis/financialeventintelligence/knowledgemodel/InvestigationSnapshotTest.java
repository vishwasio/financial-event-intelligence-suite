package io.vishwasio.feis.financialeventintelligence.knowledgemodel;

import io.vishwasio.feis.financialeventintelligence.analysis.AnalysisResult;
import io.vishwasio.feis.financialeventintelligence.analysis.Timeline;
import io.vishwasio.feis.financialeventintelligence.analysis.Verdict;
import io.vishwasio.feis.financialeventintelligence.analysis.VerdictOutcome;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InvestigationSnapshotTest {

    @Test
    void create_setsCreatedAtAndLinksInvestigation() {
        InvestigationId investigationId = InvestigationId.generate();
        Timeline timeline = Timeline.from(EvidenceGraph.of(List.of()));
        Verdict verdict = new Verdict(VerdictOutcome.INCONCLUSIVE, "No evidence.");
        AnalysisResult analysisResult = new AnalysisResult(timeline, List.of(), List.of(), verdict);
        KnowledgeModel model = KnowledgeModel.from(analysisResult, List.of());

        InvestigationSnapshot snapshot = InvestigationSnapshot.create(investigationId, model);

        assertThat(snapshot.investigationId()).isEqualTo(investigationId);
        assertThat(snapshot.knowledgeModel()).isEqualTo(model);
        assertThat(snapshot.createdAt()).isNotNull();
    }
}
