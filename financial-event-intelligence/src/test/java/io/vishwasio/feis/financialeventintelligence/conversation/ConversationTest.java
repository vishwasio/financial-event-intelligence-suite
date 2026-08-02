package io.vishwasio.feis.financialeventintelligence.conversation;

import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversationTest {

    @Test
    void start_createsEmptyConversation() {
        InvestigationId investigationId = InvestigationId.generate();

        Conversation conversation = Conversation.start(investigationId);

        assertThat(conversation.investigationId()).isEqualTo(investigationId);
        assertThat(conversation.messages()).isEmpty();
    }

    @Test
    void addMessage_appendsToConversation() {
        Conversation conversation = Conversation.start(InvestigationId.generate());
        Message message = Message.of(MessageRole.AI, "Investigation report: payment settled.", List.of());

        conversation.addMessage(message);

        assertThat(conversation.messages()).containsExactly(message);
    }

    @Test
    void addMessage_multipleMessages_preservesOrder() {
        Conversation conversation = Conversation.start(InvestigationId.generate());
        Message first = Message.of(MessageRole.AI, "Investigation report.", List.of());
        Message second = Message.of(MessageRole.ENGINEER, "Why did it fail at the bank hop?", List.of());

        conversation.addMessage(first);
        conversation.addMessage(second);

        assertThat(conversation.messages()).containsExactly(first, second);
    }

    @Test
    void messages_isUnmodifiable() {
        Conversation conversation = Conversation.start(InvestigationId.generate());

        assertThatThrownBy(() -> conversation.messages().add(
            Message.of(MessageRole.ENGINEER, "test", List.of())))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void equality_isBasedOnId() {
        InvestigationId investigationId = InvestigationId.generate();
        Conversation conversation = Conversation.start(investigationId);
        Conversation reconstituted = Conversation.reconstitute(conversation.id(), investigationId, List.of());

        assertThat(conversation).isEqualTo(reconstituted);
    }
}
