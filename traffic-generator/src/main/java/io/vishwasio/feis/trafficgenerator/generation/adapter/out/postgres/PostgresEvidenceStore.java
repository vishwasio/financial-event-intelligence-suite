package io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres;

import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceStore;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link EvidenceStore} implementation clearing all evidence tables.
 * Order matters: children before parents, to satisfy foreign key
 * constraints.
 */
public class PostgresEvidenceStore implements EvidenceStore {

    private final ProcessingAttemptJpaRepository processingAttemptRepository;
    private final PaymentRequestJpaRepository paymentRequestRepository;
    private final BankAccountJpaRepository bankAccountRepository;
    private final CustomerJpaRepository customerRepository;

    public PostgresEvidenceStore(ProcessingAttemptJpaRepository processingAttemptRepository,
                                 PaymentRequestJpaRepository paymentRequestRepository,
                                 BankAccountJpaRepository bankAccountRepository,
                                 CustomerJpaRepository customerRepository) {
        this.processingAttemptRepository = processingAttemptRepository;
        this.paymentRequestRepository = paymentRequestRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public void clearAll() {
        processingAttemptRepository.deleteAllInBatch();
        paymentRequestRepository.deleteAllInBatch();
        bankAccountRepository.deleteAllInBatch();
        customerRepository.deleteAllInBatch();
    }
}
