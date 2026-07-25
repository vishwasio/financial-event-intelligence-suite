package io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRequestJpaRepository extends JpaRepository<PaymentRequestEntity, UUID> {
}
