package io.vishwasio.feis.financialeventintelligence.investigation.application;

import io.vishwasio.feis.financialeventintelligence.analysis.AnalysisResult;
import io.vishwasio.feis.financialeventintelligence.analysis.TransactionAnalyzer;
import io.vishwasio.feis.financialeventintelligence.conversation.Conversation;
import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.conversation.MessageRole;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.AiReportGenerator;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.ConversationRepository;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceCollector;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.investigation.Investigation;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationNotFoundException;
import io.vishwasio.feis.financialeventintelligence.investigation.Subject;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.AskFollowUpQuestionCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationUseCase;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.InvestigationOutcome;
import io.vishwasio.feis.financialeventintelligence.investigation.port.out.InvestigationRepository;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.port.out.InvestigationSnapshotRepository;

import java.util.List;

public class InvestigationService implements ConductInvestigationUseCase {

    private final EvidenceCollector evidenceCollector;
    private final TransactionAnalyzer analyzer;
    private final InvestigationRepository investigationRepository;
    private final InvestigationSnapshotRepository snapshotRepository;
    private final AiReportGenerator aiReportGenerator;
    private final ConversationRepository conversationRepository;

    public InvestigationService(EvidenceCollector evidenceCollector, TransactionAnalyzer analyzer,
                                InvestigationRepository investigationRepository,
                                InvestigationSnapshotRepository snapshotRepository,
                                AiReportGenerator aiReportGenerator,
                                ConversationRepository conversationRepository) {
        this.evidenceCollector = evidenceCollector;
        this.analyzer = analyzer;
        this.investigationRepository = investigationRepository;
        this.snapshotRepository = snapshotRepository;
        this.aiReportGenerator = aiReportGenerator;
        this.conversationRepository = conversationRepository;
    }

    @Override
    public InvestigationOutcome conduct(ConductInvestigationCommand command) {
        Subject subject = Subject.of(command.subjectType(), command.subjectReference());
        Investigation investigation = Investigation.initiate(subject);
        investigation.markInProgress();

        EvidenceGraph evidenceGraph = evidenceCollector.collect(command.subjectReference());
        AnalysisResult analysisResult = analyzer.analyze(evidenceGraph);
        KnowledgeModel knowledgeModel = KnowledgeModel.from(analysisResult, evidenceGraph.all());

        investigation.complete();
        investigationRepository.save(investigation);

        InvestigationSnapshot snapshot = InvestigationSnapshot.create(investigation.id(), knowledgeModel);
        snapshotRepository.save(snapshot);

        Message report = aiReportGenerator.generateReport(knowledgeModel);
        Conversation conversation = Conversation.start(investigation.id());
        conversation.addMessage(report);
        conversationRepository.save(conversation);

        return new InvestigationOutcome(snapshot, report.content());
    }

    @Override
    public InvestigationOutcome getSnapshot(InvestigationId investigationId) {
        InvestigationSnapshot snapshot = snapshotRepository.findByInvestigationId(investigationId)
            .orElseThrow(() -> new InvestigationNotFoundException(
                "No snapshot found for investigation " + investigationId));

        String report = conversationRepository.findByInvestigationId(investigationId)
            .flatMap(conversation -> conversation.messages().stream()
                .filter(m -> m.role() == MessageRole.AI)
                .findFirst())
            .map(Message::content)
            .orElse(snapshot.knowledgeModel().summary());

        return new InvestigationOutcome(snapshot, report);
    }

    @Override
    public Message askFollowUp(AskFollowUpQuestionCommand command) {
        InvestigationSnapshot snapshot = snapshotRepository.findByInvestigationId(command.investigationId())
            .orElseThrow(() -> new InvestigationNotFoundException(
                "No snapshot found for investigation " + command.investigationId()));

        Conversation conversation = conversationRepository.findByInvestigationId(command.investigationId())
            .orElseThrow(() -> new InvestigationNotFoundException(
                "No conversation found for investigation " + command.investigationId()));

        Message answer = aiReportGenerator.answerFollowUp(snapshot.knowledgeModel(),
            conversation.messages(), command.question());

        Message engineerQuestion = Message.of(MessageRole.ENGINEER, command.question(), List.of());
        conversation.addMessage(engineerQuestion);
        conversation.addMessage(answer);
        conversationRepository.save(conversation);

        return answer;
    }
}
