package io.vishwasio.feis.financialeventintelligence.evidence.adapter.out.postgres;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Read-only projection of traffic-generator's payment_requests table.
 * financial-event-intelligence never writes to this — no setters,
 * no mutation methods, enforcing read-only access at the type level.
 */
@Entity
@Table(name = "payment_requests")
public class PaymentRequestJpaEntity {

    @Id
    private UUID id;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "bank_account_id")
    private UUID bankAccountId;

    private BigDecimal amount;

    @Column(name = "currency_code")
    private String currencyCode;

    private String status;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "settled_at")
    private Instant settledAt;

    protected PaymentRequestJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public UUID getBankAccountId() {
        return bankAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getSettledAt() {
        return settledAt;
    }
}
