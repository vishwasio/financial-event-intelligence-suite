package io.vishwasio.feis.financialeventintelligence.conversation.adapter.out.ai;

import io.vishwasio.feis.financialeventintelligence.analysis.Fact;
import io.vishwasio.feis.financialeventintelligence.analysis.Finding;
import io.vishwasio.feis.financialeventintelligence.analysis.FindingSeverity;
import io.vishwasio.feis.financialeventintelligence.analysis.Timeline;
import io.vishwasio.feis.financialeventintelligence.analysis.Verdict;
import io.vishwasio.feis.financialeventintelligence.analysis.VerdictOutcome;
import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.conversation.MessageRole;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceId;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.EvidenceReference;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.verify;

class SpringAiReportGeneratorTest {

    private ChatClient.ChatClientRequestSpec requestSpec;
    private ChatClient.CallResponseSpec callResponseSpec;
    private SpringAiReportGenerator generator;

    @BeforeEach
    void setUp() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class);
        requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        callResponseSpec = mock(ChatClient.CallResponseSpec.class);

        when(builder.defaultSystem(anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn("Generated report text");

        generator = new SpringAiReportGenerator(builder);
    }

    private KnowledgeModel sampleKnowledgeModel() {
        Timeline timeline = Timeline.from(EvidenceGraph.of(List.of()));
        Verdict verdict = new Verdict(VerdictOutcome.FAILED_PERMANENTLY, "Exhausted retries.");
        List<Finding> findings = List.of(new Finding("4 failed attempts at BANK_ADAPTER", FindingSeverity.CRITICAL));
        List<Fact> facts = List.of(new Fact("finalStatus", "DEAD_LETTERED"));
        List<EvidenceReference> references = List.of(
            new EvidenceReference(EvidenceId.generate(), "PaymentRequestEvidence"));
        return new KnowledgeModel("FAILED_PERMANENTLY: Exhausted retries.", timeline, findings, facts,
            verdict, references);
    }

    @Test
    void generateReport_returnsAiMessageWithContent() {
        Message message = generator.generateReport(sampleKnowledgeModel());

        assertThat(message.role()).isEqualTo(MessageRole.AI);
        assertThat(message.content()).isEqualTo("Generated report text");
    }

    @Test
    void generateReport_derivesCitationsFromEvidenceReferences() {
        KnowledgeModel model = sampleKnowledgeModel();

        Message message = generator.generateReport(model);

        assertThat(message.citations()).hasSize(1);
        assertThat(message.citations().get(0).evidenceReference()).isEqualTo(model.evidenceReferences().get(0));
    }

    @Test
    void generateReport_promptIncludesSummaryVerdictFindingsAndFacts() {
        generator.generateReport(sampleKnowledgeModel());

        var captor = forClass(String.class);
        verify(requestSpec).user(captor.capture());
        String prompt = captor.getValue();

        assertThat(prompt).contains("FAILED_PERMANENTLY: Exhausted retries.");
        assertThat(prompt).contains("4 failed attempts at BANK_ADAPTER");
        assertThat(prompt).contains("finalStatus = DEAD_LETTERED");
    }

    @Test
    void answerFollowUp_promptIncludesHistoryAndQuestion() {
        List<Message> history = List.of(Message.of(MessageRole.AI, "Initial report.", List.of()));

        generator.answerFollowUp(sampleKnowledgeModel(), history, "Why did it fail?");

        var captor = forClass(String.class);
        verify(requestSpec).user(captor.capture());
        String prompt = captor.getValue();

        assertThat(prompt).contains("Initial report.");
        assertThat(prompt).contains("Why did it fail?");
    }

    @Test
    void answerFollowUp_returnsAiMessage() {
        Message message = generator.answerFollowUp(sampleKnowledgeModel(), List.of(), "What happened?");

        assertThat(message.role()).isEqualTo(MessageRole.AI);
        assertThat(message.content()).isEqualTo("Generated report text");
    }
}
