package io.vishwasio.feis.financialeventintelligence.evidence.adapter.out.postgres;

import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceCollector;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceId;
import io.vishwasio.feis.financialeventintelligence.evidence.PaymentRequestEvidence;
import io.vishwasio.feis.financialeventintelligence.evidence.ProcessingAttemptEvidence;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * {@link EvidenceCollector} reading traffic-generator's Postgres
 * tables in read-only mode. Never writes — no repository save/delete
 * calls exist anywhere in this class.
 */
@Component
public class PostgresEvidenceCollector implements EvidenceCollector {

    private final PaymentRequestJpaRepository paymentRequestRepository;
    private final ProcessingAttemptJpaRepository processingAttemptRepository;

    public PostgresEvidenceCollector(PaymentRequestJpaRepository paymentRequestRepository,
                                     ProcessingAttemptJpaRepository processingAttemptRepository) {
        this.paymentRequestRepository = paymentRequestRepository;
        this.processingAttemptRepository = processingAttemptRepository;
    }

    @Override
    public EvidenceGraph collect(String subjectReference) {
        UUID paymentRequestId = UUID.fromString(subjectReference);
        List<Evidence> evidence = new ArrayList<>();

        paymentRequestRepository.findById(paymentRequestId).ifPresent(entity ->
            evidence.add(new PaymentRequestEvidence(EvidenceId.generate(), entity.getId(),
                entity.getCustomerId(), entity.getBankAccountId(), entity.getAmount(),
                entity.getCurrencyCode(), entity.getStatus(), entity.getCreatedAt(),
                entity.getSettledAt())));

        processingAttemptRepository.findByPaymentRequestId(paymentRequestId).forEach(entity ->
            evidence.add(new ProcessingAttemptEvidence(EvidenceId.generate(), entity.getPaymentRequestId(),
                entity.getHop(), entity.getOutcome(), entity.getFailureReason(), entity.getOccurredAt())));

        return EvidenceGraph.of(evidence);
    }
}
