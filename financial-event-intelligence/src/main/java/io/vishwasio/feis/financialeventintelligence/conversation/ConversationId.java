package io.vishwasio.feis.financialeventintelligence.conversation;

import java.util.Objects;
import java.util.UUID;

public record ConversationId(UUID value) {

    public ConversationId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static ConversationId generate() {
        return new ConversationId(UUID.randomUUID());
    }
}
