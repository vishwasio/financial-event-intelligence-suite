package io.vishwasio.feis.trafficgenerator.generation.adapter.out.otel;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import io.vishwasio.feis.trafficgenerator.generation.domain.CustomerId;
import io.vishwasio.feis.trafficgenerator.generation.domain.PaymentRequestId;
import io.vishwasio.feis.trafficgenerator.generation.domain.ProcessingAttempt;
import io.vishwasio.feis.trafficgenerator.generation.domain.ProcessingHop;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.ProcessingAttemptRecorded;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OtelEvidenceRecorderTest {

    private InMemorySpanExporter spanExporter;
    private OtelEvidenceRecorder recorder;

    @BeforeEach
    void setUp() {
        spanExporter = InMemorySpanExporter.create();
        SdkTracerProvider tracerProvider = SdkTracerProvider.builder()
            .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
            .build();
        Tracer tracer = OpenTelemetrySdk.builder()
            .setTracerProvider(tracerProvider)
            .build()
            .getTracer("test");
        recorder = new OtelEvidenceRecorder(tracer);
    }

    @Test
    void record_customerCreated_producesSpanWithAttributes() {
        CustomerId customerId = CustomerId.generate();

        recorder.record(new CustomerCreated(customerId, "Jordan Ellis", Instant.now()));

        List<SpanData> spans = spanExporter.getFinishedSpanItems();
        assertThat(spans).hasSize(1);
        SpanData span = spans.get(0);
        assertThat(span.getName()).isEqualTo("CustomerCreated");
        assertThat(span.getAttributes().get(AttributeKey.stringKey("displayName"))).isEqualTo("Jordan Ellis");
        assertThat(span.getAttributes().get(AttributeKey.stringKey("customerId")))
            .isEqualTo(customerId.value().toString());
    }

    @Test
    void record_processingAttemptRecorded_producesSpanWithHopAndOutcome() {
        PaymentRequestId paymentRequestId = PaymentRequestId.generate();
        ProcessingAttempt attempt = ProcessingAttempt.success(ProcessingHop.API_GATEWAY);

        recorder.record(new ProcessingAttemptRecorded(paymentRequestId, attempt));

        List<SpanData> spans = spanExporter.getFinishedSpanItems();
        assertThat(spans).hasSize(1);
        SpanData span = spans.get(0);
        assertThat(span.getName()).isEqualTo("ProcessingAttemptRecorded");
        assertThat(span.getAttributes().get(AttributeKey.stringKey("hop"))).isEqualTo("API_GATEWAY");
        assertThat(span.getAttributes().get(AttributeKey.stringKey("outcome"))).isEqualTo("SUCCESS");
    }
}
