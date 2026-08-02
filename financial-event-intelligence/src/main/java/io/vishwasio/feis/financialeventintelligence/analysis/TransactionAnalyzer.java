package io.vishwasio.feis.financialeventintelligence.analysis;

import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.PaymentRequestEvidence;
import io.vishwasio.feis.financialeventintelligence.evidence.ProcessingAttemptEvidence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Deterministically analyzes a single transaction's EvidenceGraph,
 * producing a Timeline, Findings, Facts, and a Verdict. Every
 * execution produces identical results given identical evidence.
 */
public final class TransactionAnalyzer {

    public AnalysisResult analyze(EvidenceGraph graph) {
        Timeline timeline = Timeline.from(graph);

        PaymentRequestEvidence paymentRequest = graph.all().stream()
            .filter(PaymentRequestEvidence.class::isInstance)
            .map(PaymentRequestEvidence.class::cast)
            .findFirst()
            .orElse(null);

        List<ProcessingAttemptEvidence> attempts = graph.all().stream()
            .filter(ProcessingAttemptEvidence.class::isInstance)
            .map(ProcessingAttemptEvidence.class::cast)
            .toList();

        List<Finding> findings = buildFindings(paymentRequest, attempts);
        List<Fact> facts = buildFacts(paymentRequest, attempts);
        Verdict verdict = buildVerdict(paymentRequest, attempts);

        return new AnalysisResult(timeline, findings, facts, verdict);
    }

    private List<Finding> buildFindings(PaymentRequestEvidence paymentRequest,
                                        List<ProcessingAttemptEvidence> attempts) {
        List<Finding> findings = new ArrayList<>();

        if (paymentRequest == null) {
            findings.add(new Finding("No payment request evidence found for this subject.",
                FindingSeverity.CRITICAL));
            return findings;
        }

        Map<String, Long> failuresByHop = attempts.stream()
            .filter(a -> "FAILURE".equals(a.outcome()))
            .collect(Collectors.groupingBy(ProcessingAttemptEvidence::hop, Collectors.counting()));

        failuresByHop.forEach((hop, count) -> findings.add(new Finding(
            "%d failed attempt(s) at %s".formatted(count, hop),
            count >= 3 ? FindingSeverity.CRITICAL : FindingSeverity.WARNING)));

        if ("DEAD_LETTERED".equals(paymentRequest.status())) {
            findings.add(new Finding("Payment request was dead-lettered after exhausting retries.",
                FindingSeverity.CRITICAL));
        } else if ("SETTLED".equals(paymentRequest.status())) {
            findings.add(new Finding("Payment request settled successfully.", FindingSeverity.INFO));
        }

        return findings;
    }

    private List<Fact> buildFacts(PaymentRequestEvidence paymentRequest,
                                  List<ProcessingAttemptEvidence> attempts) {
        List<Fact> facts = new ArrayList<>();

        if (paymentRequest == null) {
            return facts;
        }

        facts.add(new Fact("finalStatus", paymentRequest.status()));
        facts.add(new Fact("totalAttempts", String.valueOf(attempts.size())));
        facts.add(new Fact("amount", paymentRequest.amount().toPlainString()));
        facts.add(new Fact("currency", paymentRequest.currencyCode()));

        attempts.stream()
            .filter(a -> "FAILURE".equals(a.outcome()))
            .reduce((first, second) -> second)
            .ifPresent(lastFailure -> facts.add(new Fact("lastFailureHop", lastFailure.hop())));

        return facts;
    }

    private Verdict buildVerdict(PaymentRequestEvidence paymentRequest,
                                 List<ProcessingAttemptEvidence> attempts) {
        if (paymentRequest == null) {
            return new Verdict(VerdictOutcome.INCONCLUSIVE, "No payment request evidence available.");
        }

        return switch (paymentRequest.status()) {
            case "SETTLED" -> new Verdict(VerdictOutcome.SETTLED_SUCCESSFULLY,
                "Payment completed all pipeline hops successfully.");
            case "DEAD_LETTERED" -> new Verdict(VerdictOutcome.FAILED_PERMANENTLY,
                "Payment exhausted retries and was dead-lettered.");
            case "PROCESSING" -> new Verdict(VerdictOutcome.STILL_PROCESSING,
                "Payment has not yet reached a terminal state.");
            default -> new Verdict(VerdictOutcome.INCONCLUSIVE,
                "Unrecognized payment status: " + paymentRequest.status());
        };
    }
}
