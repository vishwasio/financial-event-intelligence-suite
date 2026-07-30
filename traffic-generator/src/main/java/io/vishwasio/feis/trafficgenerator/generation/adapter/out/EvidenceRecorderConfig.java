package io.vishwasio.feis.trafficgenerator.generation.adapter.out;

import io.opentelemetry.api.trace.Tracer;
import io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka.KafkaEvidenceRecorder;
import io.vishwasio.feis.trafficgenerator.generation.adapter.out.logging.LoggingEvidenceRecorder;
import io.vishwasio.feis.trafficgenerator.generation.adapter.out.otel.OtelEvidenceRecorder;
import io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres.*;
import io.vishwasio.feis.trafficgenerator.generation.application.TrafficGenerationService;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerateTrafficUseCase;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Wires the four evidence sink adapters into a single
 * {@link CompositeEvidenceRecorder}, which is the only
 * {@link EvidenceRecorder} bean exposed to the rest of the
 * application.
 */
@Configuration
public class EvidenceRecorderConfig {

    @Bean
    public EvidenceRecorder evidenceRecorder(KafkaTemplate<String, String> kafkaTemplate,
                                             ObjectMapper objectMapper,
                                             Tracer tracer,
                                             CustomerJpaRepository customerRepository,
                                             BankAccountJpaRepository bankAccountRepository,
                                             PaymentRequestJpaRepository paymentRequestRepository,
                                             ProcessingAttemptJpaRepository processingAttemptRepository) {
        return new CompositeEvidenceRecorder(List.of(
            new LoggingEvidenceRecorder(),
            new PostgresEvidenceRecorder(customerRepository, bankAccountRepository,
                paymentRequestRepository, processingAttemptRepository),
            new KafkaEvidenceRecorder(kafkaTemplate, objectMapper),
            new OtelEvidenceRecorder(tracer)
        ));
    }

    @Bean
    public EvidenceStore evidenceStore(CustomerJpaRepository customerRepository,
                                       BankAccountJpaRepository bankAccountRepository,
                                       PaymentRequestJpaRepository paymentRequestRepository,
                                       ProcessingAttemptJpaRepository processingAttemptRepository) {
        return new PostgresEvidenceStore(processingAttemptRepository, paymentRequestRepository,
            bankAccountRepository, customerRepository);
    }

    @Bean
    public GenerateTrafficUseCase generateTrafficUseCase(EvidenceRecorder evidenceRecorder,
                                                         EvidenceStore evidenceStore) {
        return new TrafficGenerationService(evidenceRecorder, evidenceStore);
    }
}
