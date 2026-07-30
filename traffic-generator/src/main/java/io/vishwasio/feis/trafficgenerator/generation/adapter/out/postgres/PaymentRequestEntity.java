package io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_requests")
public class PaymentRequestEntity {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "bank_account_id", nullable = false)
    private UUID bankAccountId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "currency_code", nullable = false)
    private String currencyCode;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "settled_at")
    private Instant settledAt;

    protected PaymentRequestEntity() {
    }

    public PaymentRequestEntity(UUID id, UUID customerId, UUID bankAccountId, BigDecimal amount,
                                String currencyCode, String status, Instant createdAt, Instant settledAt) {
        this.id = id;
        this.customerId = customerId;
        this.bankAccountId = bankAccountId;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.status = status;
        this.createdAt = createdAt;
        this.settledAt = settledAt;
    }

    public UUID getId() {
        return id;
    }

    public void updateStatus(String status, Instant settledAt) {
        this.status = status;
        this.settledAt = settledAt;
    }
}
