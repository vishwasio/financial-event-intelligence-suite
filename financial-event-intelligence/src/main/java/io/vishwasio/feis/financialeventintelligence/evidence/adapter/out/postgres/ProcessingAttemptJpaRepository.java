package io.vishwasio.feis.financialeventintelligence.evidence.adapter.out.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProcessingAttemptJpaRepository extends JpaRepository<ProcessingAttemptJpaEntity, UUID> {

    List<ProcessingAttemptJpaEntity> findByPaymentRequestId(UUID paymentRequestId);
}
