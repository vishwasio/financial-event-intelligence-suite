package io.vishwasio.feis.financialeventintelligence.investigation.application;

import io.vishwasio.feis.financialeventintelligence.analysis.TransactionAnalyzer;
import io.vishwasio.feis.financialeventintelligence.conversation.Conversation;
import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.conversation.MessageRole;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.AiReportGenerator;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.ConversationRepository;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceId;
import io.vishwasio.feis.financialeventintelligence.evidence.PaymentRequestEvidence;
import io.vishwasio.feis.financialeventintelligence.investigation.Investigation;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.investigation.SubjectType;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.AskFollowUpQuestionCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.InvestigationOutcome;
import io.vishwasio.feis.financialeventintelligence.investigation.port.out.InvestigationRepository;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.port.out.InvestigationSnapshotRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InvestigationServiceTest {

    private final Map<InvestigationId, Investigation> investigations = new HashMap<>();
    private final Map<InvestigationId, InvestigationSnapshot> snapshots = new HashMap<>();
    private final Map<InvestigationId, Conversation> conversations = new HashMap<>();

    private final InvestigationRepository investigationRepository = new InvestigationRepository() {
        public void save(Investigation i) { investigations.put(i.id(), i); }
        public Optional<Investigation> findById(InvestigationId id) { return Optional.ofNullable(investigations.get(id)); }
    };

    private final InvestigationSnapshotRepository snapshotRepository = new InvestigationSnapshotRepository() {
        public void save(InvestigationSnapshot s) { snapshots.put(s.investigationId(), s); }
        public Optional<InvestigationSnapshot> findByInvestigationId(InvestigationId id) {
            return Optional.ofNullable(snapshots.get(id));
        }
    };

    private final AiReportGenerator aiReportGenerator = new AiReportGenerator() {
        public Message generateReport(io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel km) {
            return Message.of(MessageRole.AI, "Test report: " + km.summary(), List.of());
        }
        public Message answerFollowUp(io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel km,
                                      List<Message> history, String question) {
            return Message.of(MessageRole.AI, "Test answer to: " + question, List.of());
        }
    };

    private final ConversationRepository conversationRepository = new ConversationRepository() {
        public void save(Conversation c) { conversations.put(c.investigationId(), c); }
        public Optional<Conversation> findByInvestigationId(InvestigationId id) {
            return Optional.ofNullable(conversations.get(id));
        }
    };

    private InvestigationService newService(PaymentRequestEvidence evidence) {
        return new InvestigationService(
            reference -> EvidenceGraph.of(List.of(evidence)),
            new TransactionAnalyzer(), investigationRepository, snapshotRepository,
            aiReportGenerator, conversationRepository);
    }

    private PaymentRequestEvidence samplePaymentRequestEvidence(UUID paymentRequestId, String status) {
        return new PaymentRequestEvidence(EvidenceId.generate(), paymentRequestId,
            UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, "USD", status,
            Instant.now(), Instant.now());
    }

    @Test
    void conduct_settledPayment_producesCompletedSnapshot() {
        UUID paymentRequestId = UUID.randomUUID();
        PaymentRequestEvidence evidence = samplePaymentRequestEvidence(paymentRequestId, "SETTLED");
        InvestigationService service = newService(evidence);

        InvestigationOutcome outcome = service.conduct(
            new ConductInvestigationCommand(SubjectType.TRANSACTION, paymentRequestId.toString()));

        assertThat(outcome.snapshot().knowledgeModel().verdict().outcome().name()).isEqualTo("SETTLED_SUCCESSFULLY");
        assertThat(outcome.report()).contains("Test report");
        assertThat(investigations).hasSize(1);
        assertThat(snapshots).hasSize(1);
    }

    @Test
    void getSnapshot_afterConduct_returnsSameSnapshot() {
        UUID paymentRequestId = UUID.randomUUID();
        PaymentRequestEvidence evidence = samplePaymentRequestEvidence(paymentRequestId, "SETTLED");
        InvestigationService service = newService(evidence);

        InvestigationOutcome created = service.conduct(
            new ConductInvestigationCommand(SubjectType.TRANSACTION, paymentRequestId.toString()));
        InvestigationOutcome retrieved = service.getSnapshot(created.snapshot().investigationId());

        assertThat(retrieved.snapshot()).isEqualTo(created.snapshot());
        assertThat(retrieved.report()).isEqualTo(created.report());
    }

    @Test
    void conduct_createsConversationWithAiReport() {
        UUID paymentRequestId = UUID.randomUUID();
        PaymentRequestEvidence evidence = samplePaymentRequestEvidence(paymentRequestId, "SETTLED");
        InvestigationService service = newService(evidence);

        InvestigationOutcome outcome = service.conduct(
            new ConductInvestigationCommand(SubjectType.TRANSACTION, paymentRequestId.toString()));

        Conversation conversation = conversations.get(outcome.snapshot().investigationId());
        assertThat(conversation).isNotNull();
        assertThat(conversation.messages()).hasSize(1);
        assertThat(conversation.messages().get(0).role()).isEqualTo(MessageRole.AI);
    }

    @Test
    void askFollowUp_appendsQuestionAndAnswerToConversation() {
        UUID paymentRequestId = UUID.randomUUID();
        PaymentRequestEvidence evidence = samplePaymentRequestEvidence(paymentRequestId, "SETTLED");
        InvestigationService service = newService(evidence);

        InvestigationOutcome outcome = service.conduct(
            new ConductInvestigationCommand(SubjectType.TRANSACTION, paymentRequestId.toString()));

        Message answer = service.askFollowUp(new AskFollowUpQuestionCommand(
            outcome.snapshot().investigationId(), "Why did this settle successfully?"));

        assertThat(answer.role()).isEqualTo(MessageRole.AI);
        assertThat(answer.content()).contains("Why did this settle successfully?");

        Conversation conversation = conversations.get(outcome.snapshot().investigationId());
        assertThat(conversation.messages()).hasSize(3);
        assertThat(conversation.messages().get(1).role()).isEqualTo(MessageRole.ENGINEER);
        assertThat(conversation.messages().get(2).role()).isEqualTo(MessageRole.AI);
    }
}
