package io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres;

import io.vishwasio.feis.trafficgenerator.generation.domain.event.BankAccountCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.GenerationEvent;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.ProcessingAttemptRecorded;
import io.vishwasio.feis.trafficgenerator.generation.domain.PaymentRequestStatus;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestStatusChanged;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link EvidenceRecorder} that persists each {@link GenerationEvent} as a
 * relational row via Flyway-managed tables. Not a Spring-managed
 * EvidenceRecorder bean itself — wired manually into
 * CompositeEvidenceRecorder (Slice 5) alongside the other sink adapters.
 */
public class PostgresEvidenceRecorder implements EvidenceRecorder {

    private final CustomerJpaRepository customerRepository;
    private final BankAccountJpaRepository bankAccountRepository;
    private final PaymentRequestJpaRepository paymentRequestRepository;
    private final ProcessingAttemptJpaRepository processingAttemptRepository;

    public PostgresEvidenceRecorder(CustomerJpaRepository customerRepository,
                                    BankAccountJpaRepository bankAccountRepository,
                                    PaymentRequestJpaRepository paymentRequestRepository,
                                    ProcessingAttemptJpaRepository processingAttemptRepository) {
        this.customerRepository = customerRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.paymentRequestRepository = paymentRequestRepository;
        this.processingAttemptRepository = processingAttemptRepository;
    }

    @Override
    @Transactional
    public void record(GenerationEvent event) {
        switch (event) {
            case CustomerCreated e -> customerRepository.save(
                new CustomerEntity(e.customerId().value(), e.displayName()));

            case BankAccountCreated e -> bankAccountRepository.save(
                new BankAccountEntity(e.bankAccountId().value(), e.ownerId().value(),
                    e.bankIdentifier(), e.accountNumber()));

            case PaymentRequestCreated e -> paymentRequestRepository.save(
                new PaymentRequestEntity(e.paymentRequestId().value(), e.customerId().value(),
                    e.bankAccountId().value(), e.amount().value(), e.amount().currencyCode(),
                    "CREATED", e.occurredAt(), null));

            case ProcessingAttemptRecorded e -> processingAttemptRepository.save(
                new ProcessingAttemptEntity(e.paymentRequestId().value(),
                    e.attempt().hop().name(), e.attempt().outcome().name(),
                    e.attempt().failureReason() != null ? e.attempt().failureReason().name() : null,
                    e.attempt().occurredAt()));
            case PaymentRequestStatusChanged e -> {
                PaymentRequestEntity entity = paymentRequestRepository.findById(e.paymentRequestId().value())
                    .orElseThrow();
                entity.updateStatus(e.status().name(),
                    e.status() == PaymentRequestStatus.SETTLED ? e.occurredAt() : null);
                paymentRequestRepository.save(entity);
            }

        }
    }
}
