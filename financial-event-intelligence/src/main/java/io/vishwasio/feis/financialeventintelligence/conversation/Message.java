package io.vishwasio.feis.financialeventintelligence.conversation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record Message(MessageId id, MessageRole role, String content, List<Citation> citations,
                      Instant sentAt) {

    public Message {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(role, "role must not be null");
        Objects.requireNonNull(content, "content must not be null");
        Objects.requireNonNull(citations, "citations must not be null");
        Objects.requireNonNull(sentAt, "sentAt must not be null");
        if (content.isBlank()) {
            throw new IllegalArgumentException("content must not be blank");
        }
        citations = List.copyOf(citations);
    }

    public static Message of(MessageRole role, String content, List<Citation> citations) {
        return new Message(MessageId.generate(), role, content, citations, Instant.now());
    }
}
