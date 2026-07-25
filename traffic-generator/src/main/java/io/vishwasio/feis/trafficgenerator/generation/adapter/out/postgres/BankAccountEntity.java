package io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "bank_accounts")
public class BankAccountEntity {

    @Id
    private UUID id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "bank_identifier", nullable = false)
    private String bankIdentifier;

    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    protected BankAccountEntity() {
    }

    public BankAccountEntity(UUID id, UUID ownerId, String bankIdentifier, String accountNumber) {
        this.id = id;
        this.ownerId = ownerId;
        this.bankIdentifier = bankIdentifier;
        this.accountNumber = accountNumber;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getBankIdentifier() {
        return bankIdentifier;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
