package io.vishwasio.feis.financialeventintelligence.analysis;

import java.util.Objects;

/**
 * A derived observation about the investigation subject — not raw
 * evidence, but a conclusion drawn from it (e.g. "payment failed at
 * BANK_ADAPTER after exhausting retries").
 */
public record Finding(String description, FindingSeverity severity) {

    public Finding {
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(severity, "severity must not be null");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
    }
}
