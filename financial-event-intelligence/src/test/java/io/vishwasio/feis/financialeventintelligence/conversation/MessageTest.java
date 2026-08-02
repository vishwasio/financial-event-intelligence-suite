package io.vishwasio.feis.financialeventintelligence.conversation;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessageTest {

    @Test
    void of_createsMessageWithGeneratedIdAndTimestamp() {
        Message message = Message.of(MessageRole.ENGINEER, "What happened?", List.of());

        assertThat(message.id()).isNotNull();
        assertThat(message.role()).isEqualTo(MessageRole.ENGINEER);
        assertThat(message.sentAt()).isNotNull();
    }

    @Test
    void constructor_rejectsBlankContent() {
        assertThatThrownBy(() -> Message.of(MessageRole.AI, " ", List.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
