package io.vishwasio.feis.financialeventintelligence.knowledgemodel;

import io.vishwasio.feis.financialeventintelligence.analysis.AnalysisResult;
import io.vishwasio.feis.financialeventintelligence.analysis.Timeline;
import io.vishwasio.feis.financialeventintelligence.analysis.Verdict;
import io.vishwasio.feis.financialeventintelligence.analysis.VerdictOutcome;
import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceId;
import io.vishwasio.feis.financialeventintelligence.evidence.PaymentRequestEvidence;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeModelTest {

    @Test
    void from_buildsSummaryAndEvidenceReferences() {
        PaymentRequestEvidence payment = new PaymentRequestEvidence(EvidenceId.generate(), UUID.randomUUID(),
            UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, "USD", "SETTLED",
            Instant.now(), Instant.now());
        List<Evidence> sourceEvidence = List.of(payment);
        Timeline timeline = Timeline.from(EvidenceGraph.of(sourceEvidence));
        Verdict verdict = new Verdict(VerdictOutcome.SETTLED_SUCCESSFULLY, "All hops succeeded.");
        AnalysisResult analysisResult = new AnalysisResult(timeline, List.of(), List.of(), verdict);

        KnowledgeModel model = KnowledgeModel.from(analysisResult, sourceEvidence);

        assertThat(model.summary()).contains("SETTLED_SUCCESSFULLY");
        assertThat(model.evidenceReferences()).hasSize(1);
        assertThat(model.evidenceReferences().get(0).evidenceId()).isEqualTo(payment.id());
    }
}
