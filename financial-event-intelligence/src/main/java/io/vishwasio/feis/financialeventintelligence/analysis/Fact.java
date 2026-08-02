package io.vishwasio.feis.financialeventintelligence.analysis;

import java.util.Objects;

/**
 * A single, atomic, named data point extracted for the knowledge
 * model (e.g. name="finalStatus", value="DEAD_LETTERED").
 */
public record Fact(String name, String value) {

    public Fact {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(value, "value must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
    }
}
