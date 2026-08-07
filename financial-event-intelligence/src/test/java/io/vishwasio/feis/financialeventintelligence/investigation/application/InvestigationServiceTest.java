package io.vishwasio.feis.financialeventintelligence.investigation.application;

import io.vishwasio.feis.financialeventintelligence.analysis.TransactionAnalyzer;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceId;
import io.vishwasio.feis.financialeventintelligence.evidence.PaymentRequestEvidence;
import io.vishwasio.feis.financialeventintelligence.investigation.Investigation;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.investigation.SubjectType;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.out.InvestigationRepository;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.port.out.InvestigationSnapshotRepository;
import org.junit.jupiter.api.Test;

import io.vishwasio.feis.financialeventintelligence.conversation.Conversation;
import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.conversation.MessageRole;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.AiReportGenerator;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.ConversationRepository;
import java.util.List;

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

    private final InvestigationRepository investigationRepository = new InvestigationRepository() {
        public void save(Investigation i) { investigations.put(i.id(), i); }
        public Optional<Investigation> findById(InvestigationId id) { return Optional.ofNullable(investigations.get(id)); }
    };

    private final Map<InvestigationId, Conversation> conversations = new HashMap<>();

    private final AiReportGenerator aiReportGenerator = knowledgeModel ->
        Message.of(MessageRole.AI, "Test report: " + knowledgeModel.summary(), List.of());

    private final ConversationRepository conversationRepository = new ConversationRepository() {
        public void save(Conversation c) { conversations.put(c.investigationId(), c); }
        public Optional<Conversation> findByInvestigationId(InvestigationId id) {
            return Optional.ofNullable(conversations.get(id));
        }
    };

    private final InvestigationSnapshotRepository snapshotRepository = new InvestigationSnapshotRepository() {
        public void save(InvestigationSnapshot s) { snapshots.put(s.investigationId(), s); }
        public Optional<InvestigationSnapshot> findByInvestigationId(InvestigationId id) {
            return Optional.ofNullable(snapshots.get(id));
        }
    };

    @Test
    void conduct_settledPayment_producesCompletedSnapshot() {
        UUID paymentRequestId = UUID.randomUUID();
        PaymentRequestEvidence evidence = new PaymentRequestEvidence(EvidenceId.generate(), paymentRequestId,
            UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, "USD", "SETTLED",
            Instant.now(), Instant.now());

        InvestigationService service = new InvestigationService(
            reference -> EvidenceGraph.of(List.of(evidence)),
            new TransactionAnalyzer(), investigationRepository, snapshotRepository,
            aiReportGenerator, conversationRepository);

        InvestigationSnapshot snapshot = service.conduct(
            new ConductInvestigationCommand(SubjectType.TRANSACTION, paymentRequestId.toString()));

        assertThat(snapshot.knowledgeModel().verdict().outcome().name()).isEqualTo("SETTLED_SUCCESSFULLY");
        assertThat(investigations).hasSize(1);
        assertThat(snapshots).hasSize(1);
    }

    @Test
    void getSnapshot_afterConduct_returnsSameSnapshot() {
        UUID paymentRequestId = UUID.randomUUID();
        PaymentRequestEvidence evidence = new PaymentRequestEvidence(EvidenceId.generate(), paymentRequestId,
            UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, "USD", "SETTLED",
            Instant.now(), Instant.now());

        InvestigationService service = new InvestigationService(
            reference -> EvidenceGraph.of(List.of(evidence)),
            new TransactionAnalyzer(), investigationRepository, snapshotRepository,
            aiReportGenerator, conversationRepository);

        InvestigationSnapshot created = service.conduct(
            new ConductInvestigationCommand(SubjectType.TRANSACTION, paymentRequestId.toString()));
        InvestigationSnapshot retrieved = service.getSnapshot(created.investigationId());

        assertThat(retrieved).isEqualTo(created);
    }

    @Test
    void conduct_createsConversationWithAiReport() {
        UUID paymentRequestId = UUID.randomUUID();
        PaymentRequestEvidence evidence = new PaymentRequestEvidence(EvidenceId.generate(), paymentRequestId,
            UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, "USD", "SETTLED",
            Instant.now(), Instant.now());

        InvestigationService service = new InvestigationService(
            reference -> EvidenceGraph.of(List.of(evidence)),
            new TransactionAnalyzer(), investigationRepository, snapshotRepository,
            aiReportGenerator, conversationRepository);

        InvestigationSnapshot snapshot = service.conduct(
            new ConductInvestigationCommand(SubjectType.TRANSACTION, paymentRequestId.toString()));

        Conversation conversation = conversations.get(snapshot.investigationId());
        assertThat(conversation).isNotNull();
        assertThat(conversation.messages()).hasSize(1);
        assertThat(conversation.messages().get(0).role().name()).isEqualTo("AI");
    }
}
