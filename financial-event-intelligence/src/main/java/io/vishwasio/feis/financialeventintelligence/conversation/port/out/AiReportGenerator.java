package io.vishwasio.feis.financialeventintelligence.conversation.port.out;

import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel;

import java.util.List;

/**
 * Outbound port for AI-generated content. Implementations must only
 * ever receive a KnowledgeModel — never raw Evidence or
 * infrastructure details — per spec: AI explains facts, it never
 * computes or invents them.
 */
public interface AiReportGenerator {

    Message generateReport(KnowledgeModel knowledgeModel);

    Message answerFollowUp(KnowledgeModel knowledgeModel, List<Message> conversationHistory, String question);
}
