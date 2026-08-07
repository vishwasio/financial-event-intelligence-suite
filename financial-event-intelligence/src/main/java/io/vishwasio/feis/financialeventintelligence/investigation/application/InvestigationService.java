package io.vishwasio.feis.financialeventintelligence.investigation.application;

import io.vishwasio.feis.financialeventintelligence.analysis.AnalysisResult;
import io.vishwasio.feis.financialeventintelligence.analysis.TransactionAnalyzer;
import io.vishwasio.feis.financialeventintelligence.conversation.Conversation;
import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.AiReportGenerator;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.ConversationRepository;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceCollector;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.investigation.Investigation;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.investigation.Subject;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationUseCase;
import io.vishwasio.feis.financialeventintelligence.investigation.port.out.InvestigationRepository;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.port.out.InvestigationSnapshotRepository;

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
    public InvestigationSnapshot conduct(ConductInvestigationCommand command) {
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

        return snapshot;
    }

    @Override
    public InvestigationSnapshot getSnapshot(InvestigationId investigationId) {
        return snapshotRepository.findByInvestigationId(investigationId)
            .orElseThrow(() -> new IllegalArgumentException(
                "No snapshot found for investigation " + investigationId));
    }
}
