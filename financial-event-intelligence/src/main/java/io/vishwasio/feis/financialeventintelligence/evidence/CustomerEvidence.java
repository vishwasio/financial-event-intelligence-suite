package io.vishwasio.feis.financialeventintelligence.evidence;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record CustomerEvidence(EvidenceId id, UUID customerId, String displayName, Instant occurredAt)
    implements Evidence {

    public CustomerEvidence {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(displayName, "displayName must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
