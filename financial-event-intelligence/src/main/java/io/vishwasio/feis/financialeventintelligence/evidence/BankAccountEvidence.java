package io.vishwasio.feis.financialeventintelligence.evidence;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record BankAccountEvidence(EvidenceId id, UUID bankAccountId, UUID ownerId, String bankIdentifier,
                                  String accountNumber, Instant occurredAt) implements Evidence {

    public BankAccountEvidence {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(bankAccountId, "bankAccountId must not be null");
        Objects.requireNonNull(ownerId, "ownerId must not be null");
        Objects.requireNonNull(bankIdentifier, "bankIdentifier must not be null");
        Objects.requireNonNull(accountNumber, "accountNumber must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
