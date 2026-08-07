package io.vishwasio.feis.financialeventintelligence.conversation.port.out;

import io.vishwasio.feis.financialeventintelligence.conversation.Conversation;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;

import java.util.Optional;

public interface ConversationRepository {

    void save(Conversation conversation);

    Optional<Conversation> findByInvestigationId(InvestigationId investigationId);
}
