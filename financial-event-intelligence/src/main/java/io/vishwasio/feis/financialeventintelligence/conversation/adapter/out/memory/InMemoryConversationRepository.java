package io.vishwasio.feis.financialeventintelligence.conversation.adapter.out.memory;

import io.vishwasio.feis.financialeventintelligence.conversation.Conversation;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.ConversationRepository;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryConversationRepository implements ConversationRepository {

    private final Map<InvestigationId, Conversation> store = new ConcurrentHashMap<>();

    @Override
    public void save(Conversation conversation) {
        store.put(conversation.investigationId(), conversation);
    }

    @Override
    public Optional<Conversation> findByInvestigationId(InvestigationId investigationId) {
        return Optional.ofNullable(store.get(investigationId));
    }
}
