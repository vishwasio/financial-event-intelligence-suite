package io.vishwasio.feis.financialeventintelligence.conversation;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A conversation about a single investigation, tied to its
 * Investigation Snapshot. Every investigation owns exactly one
 * conversation; the first message is conventionally the AI-generated
 * investigation report, with subsequent messages as follow-up
 * discussion — enforced by the application layer (Milestone 9), not
 * as a domain invariant here.
 */
public final class Conversation {

    private final ConversationId id;
    private final InvestigationId investigationId;
    private final List<Message> messages;

    private Conversation(ConversationId id, InvestigationId investigationId, List<Message> messages) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.investigationId = Objects.requireNonNull(investigationId, "investigationId must not be null");
        this.messages = new ArrayList<>(Objects.requireNonNull(messages, "messages must not be null"));
    }

    public static Conversation start(InvestigationId investigationId) {
        return new Conversation(ConversationId.generate(), investigationId, List.of());
    }

    public static Conversation reconstitute(ConversationId id, InvestigationId investigationId,
                                            List<Message> messages) {
        return new Conversation(id, investigationId, messages);
    }

    public void addMessage(Message message) {
        Objects.requireNonNull(message, "message must not be null");
        messages.add(message);
    }

    public ConversationId id() {
        return id;
    }

    public InvestigationId investigationId() {
        return investigationId;
    }

    public List<Message> messages() {
        return Collections.unmodifiableList(messages);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Conversation that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
