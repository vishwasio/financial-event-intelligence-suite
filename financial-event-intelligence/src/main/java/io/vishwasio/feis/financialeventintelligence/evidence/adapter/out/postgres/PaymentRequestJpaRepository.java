package io.vishwasio.feis.financialeventintelligence.evidence.adapter.out.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRequestJpaRepository extends JpaRepository<PaymentRequestJpaEntity, UUID> {
}
