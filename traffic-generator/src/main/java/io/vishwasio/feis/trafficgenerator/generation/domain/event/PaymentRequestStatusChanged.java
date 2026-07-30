package io.vishwasio.feis.trafficgenerator.generation.domain.event;

import io.vishwasio.feis.trafficgenerator.generation.domain.PaymentRequestId;
import io.vishwasio.feis.trafficgenerator.generation.domain.PaymentRequestStatus;

import java.time.Instant;
import java.util.Objects;

public record PaymentRequestStatusChanged(PaymentRequestId paymentRequestId, PaymentRequestStatus status,
                                          Instant occurredAt) implements GenerationEvent {

    public PaymentRequestStatusChanged {
        Objects.requireNonNull(paymentRequestId, "paymentRequestId must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
