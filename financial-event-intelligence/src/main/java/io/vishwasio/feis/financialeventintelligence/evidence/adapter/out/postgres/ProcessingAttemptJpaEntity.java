package io.vishwasio.feis.financialeventintelligence.evidence.adapter.out.postgres;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processing_attempts")
public class ProcessingAttemptJpaEntity {

    @Id
    private UUID id;

    @Column(name = "payment_request_id")
    private UUID paymentRequestId;

    private String hop;

    private String outcome;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "occurred_at")
    private Instant occurredAt;

    protected ProcessingAttemptJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public UUID getPaymentRequestId() {
        return paymentRequestId;
    }

    public String getHop() {
        return hop;
    }

    public String getOutcome() {
        return outcome;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
