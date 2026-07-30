package io.vishwasio.feis.trafficgenerator.generation.adapter.out.otel;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.BankAccountCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.GenerationEvent;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.ProcessingAttemptRecorded;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestStatusChanged;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;

/**
 * {@link EvidenceRecorder} that wraps each {@link GenerationEvent} in an
 * OpenTelemetry span, with the event's key fields as span attributes.
 * Not a Spring-managed EvidenceRecorder bean itself — wired manually
 * into CompositeEvidenceRecorder alongside the other sink adapters.
 */
public class OtelEvidenceRecorder implements EvidenceRecorder {

    private final Tracer tracer;

    public OtelEvidenceRecorder(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    public void record(GenerationEvent event) {
        Span span = tracer.spanBuilder(event.getClass().getSimpleName()).startSpan();
        try {
            switch (event) {
                case CustomerCreated e -> {
                    span.setAttribute("customerId", e.customerId().value().toString());
                    span.setAttribute("displayName", e.displayName());
                }
                case BankAccountCreated e -> {
                    span.setAttribute("bankAccountId", e.bankAccountId().value().toString());
                    span.setAttribute("ownerId", e.ownerId().value().toString());
                    span.setAttribute("bankIdentifier", e.bankIdentifier());
                }
                case PaymentRequestCreated e -> {
                    span.setAttribute("paymentRequestId", e.paymentRequestId().value().toString());
                    span.setAttribute("customerId", e.customerId().value().toString());
                    span.setAttribute("bankAccountId", e.bankAccountId().value().toString());
                    span.setAttribute("amount", e.amount().value().toString());
                    span.setAttribute("currency", e.amount().currencyCode());
                }
                case ProcessingAttemptRecorded e -> {
                    span.setAttribute("paymentRequestId", e.paymentRequestId().value().toString());
                    span.setAttribute("hop", e.attempt().hop().name());
                    span.setAttribute("outcome", e.attempt().outcome().name());
                    if (e.attempt().failureReason() != null) {
                        span.setAttribute("failureReason", e.attempt().failureReason().name());
                    }
                }
                case PaymentRequestStatusChanged e -> {
                    span.setAttribute("paymentRequestId", e.paymentRequestId().value().toString());
                    span.setAttribute("status", e.status().name());
                }
            }
        } finally {
            span.end();
        }
    }
}
