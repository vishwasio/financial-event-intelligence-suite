package io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka;

import io.vishwasio.feis.trafficgenerator.generation.domain.event.BankAccountCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.GenerationEvent;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.ProcessingAttemptRecorded;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestStatusChanged;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.ObjectMapper;

import static io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka.KafkaTopicConfig.GENERATION_EVENTS_TOPIC;

/**
 * {@link EvidenceRecorder} that publishes each {@link GenerationEvent} as
 * JSON to the generation-events topic, keyed by the relevant aggregate
 * ID so events about the same payment request stay ordered within a
 * partition. Not a Spring-managed EvidenceRecorder bean itself — wired
 * manually into CompositeEvidenceRecorder alongside the other sinks.
 */
public class KafkaEvidenceRecorder implements EvidenceRecorder {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaEvidenceRecorder(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void record(GenerationEvent event) {
        String key = switch (event) {
            case CustomerCreated e -> e.customerId().value().toString();
            case BankAccountCreated e -> e.bankAccountId().value().toString();
            case PaymentRequestCreated e -> e.paymentRequestId().value().toString();
            case ProcessingAttemptRecorded e -> e.paymentRequestId().value().toString();
            case PaymentRequestStatusChanged e -> e.paymentRequestId().value().toString();
        };

        String eventType = event.getClass().getSimpleName();
        String payload = objectMapper.writeValueAsString(new EvidenceEnvelope(eventType, event));

        kafkaTemplate.send(GENERATION_EVENTS_TOPIC, key, payload);
    }
}
