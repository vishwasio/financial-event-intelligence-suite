package io.vishwasio.feis.financialeventintelligence.conversation.adapter.out.ai;

import io.vishwasio.feis.financialeventintelligence.analysis.Fact;
import io.vishwasio.feis.financialeventintelligence.analysis.Finding;
import io.vishwasio.feis.financialeventintelligence.conversation.Citation;
import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.conversation.MessageRole;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.AiReportGenerator;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.EvidenceReference;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Generates the investigation report via an LLM (Groq, OpenAI-compatible
 * API). The prompt is built exclusively from KnowledgeModel fields —
 * this class has no access to raw Evidence or infrastructure, so it
 * structurally cannot leak them into the prompt even by mistake.
 */
@Component
public class SpringAiReportGenerator implements AiReportGenerator {

    private static final String SYSTEM_PROMPT = """
            You are an engineering assistant explaining the results of a
            deterministic financial transaction investigation. You are
            given a summary, findings, facts, and a verdict that have
            already been computed deterministically — you must not
            invent, alter, or contradict any of them. Your job is only
            to explain them clearly to a software engineer in plain
            language. Reference the findings and facts you were given;
            do not introduce new claims.
            """;

    private final ChatClient chatClient;

    public SpringAiReportGenerator(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build();
    }

    @Override
    public Message generateReport(KnowledgeModel knowledgeModel) {
        String prompt = buildPrompt(knowledgeModel);

        String response = chatClient.prompt()
            .user(prompt)
            .call()
            .content();

        List<Citation> citations = knowledgeModel.evidenceReferences().stream()
            .map(Citation::new)
            .toList();

        return Message.of(MessageRole.AI, response, citations);
    }

    private String buildPrompt(KnowledgeModel knowledgeModel) {
        StringBuilder sb = new StringBuilder();
        sb.append("Summary: ").append(knowledgeModel.summary()).append("\n\n");
        sb.append("Verdict: ").append(knowledgeModel.verdict().outcome())
            .append(" — ").append(knowledgeModel.verdict().explanation()).append("\n\n");

        sb.append("Findings:\n");
        for (Finding finding : knowledgeModel.findings()) {
            sb.append("- [").append(finding.severity()).append("] ")
                .append(finding.description()).append("\n");
        }

        sb.append("\nFacts:\n");
        for (Fact fact : knowledgeModel.facts()) {
            sb.append("- ").append(fact.name()).append(" = ").append(fact.value()).append("\n");
        }

        sb.append("\nWrite a short (2-4 sentence) investigation report for an engineer, ")
            .append("based only on the above.");

        return sb.toString();
    }

    @Override
    public Message answerFollowUp(KnowledgeModel knowledgeModel, List<Message> conversationHistory,
                                  String question) {
        StringBuilder sb = new StringBuilder();
        sb.append(buildPrompt(knowledgeModel));
        sb.append("\n\nConversation so far:\n");
        for (Message message : conversationHistory) {
            sb.append(message.role()).append(": ").append(message.content()).append("\n");
        }
        sb.append("\nEngineer's follow-up question: ").append(question);
        sb.append("\n\nAnswer using only the summary, findings, facts, and verdict above. ")
            .append("Do not invent new information.");

        String response = chatClient.prompt()
            .user(sb.toString())
            .call()
            .content();

        List<Citation> citations = knowledgeModel.evidenceReferences().stream()
            .map(Citation::new)
            .toList();

        return Message.of(MessageRole.AI, response, citations);
    }
}
