package io.vishwasio.feis.financialeventintelligence.investigation.adapter.out;

import io.vishwasio.feis.financialeventintelligence.analysis.TransactionAnalyzer;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.AiReportGenerator;
import io.vishwasio.feis.financialeventintelligence.conversation.port.out.ConversationRepository;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceCollector;
import io.vishwasio.feis.financialeventintelligence.investigation.application.InvestigationService;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationUseCase;
import io.vishwasio.feis.financialeventintelligence.investigation.port.out.InvestigationRepository;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.port.out.InvestigationSnapshotRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InvestigationServiceConfig {

    @Bean
    public TransactionAnalyzer transactionAnalyzer() {
        return new TransactionAnalyzer();
    }

    @Bean
    public ConductInvestigationUseCase conductInvestigationUseCase(EvidenceCollector evidenceCollector,
                                                                   TransactionAnalyzer analyzer,
                                                                   InvestigationRepository investigationRepository,
                                                                   InvestigationSnapshotRepository snapshotRepository,
                                                                   AiReportGenerator aiReportGenerator,
                                                                   ConversationRepository conversationRepository) {
        return new InvestigationService(evidenceCollector, analyzer, investigationRepository, snapshotRepository,
            aiReportGenerator, conversationRepository);
    }
}
