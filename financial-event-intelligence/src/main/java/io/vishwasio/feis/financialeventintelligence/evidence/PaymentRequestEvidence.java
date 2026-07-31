package io.vishwasio.feis.financialeventintelligence.evidence;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record PaymentRequestEvidence(EvidenceId id, UUID paymentRequestId, UUID customerId, UUID bankAccountId,
                                     BigDecimal amount, String currencyCode, String status,
                                     Instant occurredAt, Instant settledAt) implements Evidence {

    public PaymentRequestEvidence {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(paymentRequestId, "paymentRequestId must not be null");
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(bankAccountId, "bankAccountId must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currencyCode, "currencyCode must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }

    public Optional<Instant> settledAtOptional() {
        return Optional.ofNullable(settledAt);
    }
}
