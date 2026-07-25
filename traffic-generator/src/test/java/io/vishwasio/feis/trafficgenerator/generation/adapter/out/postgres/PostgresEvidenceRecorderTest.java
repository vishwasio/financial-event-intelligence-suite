package io.vishwasio.feis.trafficgenerator.generation.adapter.out.postgres;

import io.vishwasio.feis.trafficgenerator.generation.domain.CustomerId;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
@Import(PostgresEvidenceRecorder.class)
class PostgresEvidenceRecorderTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private PostgresEvidenceRecorder recorder;

    @Autowired
    private CustomerJpaRepository customerRepository;

    @Test
    void record_customerCreated_persistsCustomerRow() {
        CustomerId customerId = CustomerId.generate();
        CustomerCreated event = new CustomerCreated(customerId, "Jordan Ellis", Instant.now());

        recorder.record(event);

        Optional<CustomerEntity> saved = customerRepository.findById(customerId.value());
        assertThat(saved).isPresent();
        assertThat(saved.get().getDisplayName()).isEqualTo("Jordan Ellis");
    }
}
