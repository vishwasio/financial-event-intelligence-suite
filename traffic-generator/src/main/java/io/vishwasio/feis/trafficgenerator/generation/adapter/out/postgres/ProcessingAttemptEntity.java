package io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processing_attempts")
public class ProcessingAttemptEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "payment_request_id", nullable = false)
    private UUID paymentRequestId;

    @Column(nullable = false)
    private String hop;

    @Column(nullable = false)
    private String outcome;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected ProcessingAttemptEntity() {
    }

    public ProcessingAttemptEntity(UUID paymentRequestId, String hop, String outcome,
                                   String failureReason, Instant occurredAt) {
        this.paymentRequestId = paymentRequestId;
        this.hop = hop;
        this.outcome = outcome;
        this.failureReason = failureReason;
        this.occurredAt = occurredAt;
    }

    public UUID getId() {
        return id;
    }
}
