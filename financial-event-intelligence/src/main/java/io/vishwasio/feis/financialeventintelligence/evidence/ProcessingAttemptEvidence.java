package io.vishwasio.feis.financialeventintelligence.evidence;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record ProcessingAttemptEvidence(EvidenceId id, UUID paymentRequestId, String hop, String outcome,
                                        String failureReason, Instant occurredAt) implements Evidence {

    public ProcessingAttemptEvidence {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(paymentRequestId, "paymentRequestId must not be null");
        Objects.requireNonNull(hop, "hop must not be null");
        Objects.requireNonNull(outcome, "outcome must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }

    public Optional<String> failureReasonOptional() {
        return Optional.ofNullable(failureReason);
    }
}
