package io.vishwasio.feis.financialeventintelligence.conversation;

import java.util.Objects;
import java.util.UUID;

public record MessageId(UUID value) {

    public MessageId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static MessageId generate() {
        return new MessageId(UUID.randomUUID());
    }
}
