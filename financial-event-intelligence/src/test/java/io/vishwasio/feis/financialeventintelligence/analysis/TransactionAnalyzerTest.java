package io.vishwasio.feis.financialeventintelligence.analysis;

import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceId;
import io.vishwasio.feis.financialeventintelligence.evidence.PaymentRequestEvidence;
import io.vishwasio.feis.financialeventintelligence.evidence.ProcessingAttemptEvidence;
import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionAnalyzerTest {

    private final TransactionAnalyzer analyzer = new TransactionAnalyzer();

    @Test
    void analyze_settledPayment_producesSuccessVerdict() {
        UUID paymentId = UUID.randomUUID();
        PaymentRequestEvidence payment = new PaymentRequestEvidence(EvidenceId.generate(), paymentId,
            UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, "USD", "SETTLED",
            Instant.now(), Instant.now());
        ProcessingAttemptEvidence attempt = new ProcessingAttemptEvidence(EvidenceId.generate(), paymentId,
            "API_GATEWAY", "SUCCESS", null, Instant.now());

        EvidenceGraph graph = EvidenceGraph.of(List.of(payment, attempt));

        AnalysisResult result = analyzer.analyze(graph);

        assertThat(result.verdict().outcome()).isEqualTo(VerdictOutcome.SETTLED_SUCCESSFULLY);
        assertThat(result.facts()).contains(new Fact("finalStatus", "SETTLED"));
        assertThat(result.findings()).anyMatch(f -> f.description().contains("settled successfully"));
    }

    @Test
    void analyze_deadLetteredPayment_producesFailureVerdictWithFindings() {
        UUID paymentId = UUID.randomUUID();
        PaymentRequestEvidence payment = new PaymentRequestEvidence(EvidenceId.generate(), paymentId,
            UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, "USD", "DEAD_LETTERED",
            Instant.now(), null);
        List<ProcessingAttemptEvidence> attempts = List.of(
            new ProcessingAttemptEvidence(EvidenceId.generate(), paymentId, "BANK_ADAPTER", "FAILURE",
                "BANK_REJECTION", Instant.now()),
            new ProcessingAttemptEvidence(EvidenceId.generate(), paymentId, "BANK_ADAPTER", "FAILURE",
                "BANK_REJECTION", Instant.now()),
            new ProcessingAttemptEvidence(EvidenceId.generate(), paymentId, "BANK_ADAPTER", "FAILURE",
                "BANK_REJECTION", Instant.now()),
            new ProcessingAttemptEvidence(EvidenceId.generate(), paymentId, "BANK_ADAPTER", "FAILURE",
                "BANK_REJECTION", Instant.now()));

        List<Evidence> allEvidence = new ArrayList<>();
        allEvidence.add(payment);
        allEvidence.addAll(attempts);
        EvidenceGraph graph = EvidenceGraph.of(allEvidence);
        AnalysisResult result = analyzer.analyze(graph);

        assertThat(result.verdict().outcome()).isEqualTo(VerdictOutcome.FAILED_PERMANENTLY);
        assertThat(result.facts()).contains(new Fact("totalAttempts", "4"), new Fact("lastFailureHop", "BANK_ADAPTER"));
        assertThat(result.findings()).anyMatch(f -> f.severity() == FindingSeverity.CRITICAL);
    }

    @Test
    void analyze_emptyGraph_producesInconclusiveVerdict() {
        EvidenceGraph graph = EvidenceGraph.of(List.of());

        AnalysisResult result = analyzer.analyze(graph);

        assertThat(result.verdict().outcome()).isEqualTo(VerdictOutcome.INCONCLUSIVE);
    }
}
