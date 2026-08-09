package io.vishwasio.feis.financialeventintelligence.investigation.adapter.in.web;

import io.vishwasio.feis.financialeventintelligence.conversation.Message;

public record FollowUpResponse(String answer) {

    public static FollowUpResponse from(Message message) {
        return new FollowUpResponse(message.content());
    }
}
