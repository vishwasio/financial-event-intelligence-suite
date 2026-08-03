package io.vishwasio.feis.financialeventintelligence.evidence.adapter.out.postgres;

import io.vishwasio.feis.financialeventintelligence.evidence.Evidence;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import io.vishwasio.feis.financialeventintelligence.evidence.PaymentRequestEvidence;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.sql.Timestamp;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
@Import(PostgresEvidenceCollector.class)
class PostgresEvidenceCollectorTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @org.springframework.test.context.DynamicPropertySource
    static void datasourceProperties(org.springframework.test.context.DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private PostgresEvidenceCollector collector;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Test
    void collect_returnsEvidenceForKnownPaymentRequest() {
        UUID customerId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        UUID paymentRequestId = UUID.randomUUID();

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS customers (id UUID PRIMARY KEY, display_name VARCHAR(255));
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS bank_accounts (id UUID PRIMARY KEY, owner_id UUID,
                    bank_identifier VARCHAR(255), account_number VARCHAR(255));
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS payment_requests (id UUID PRIMARY KEY, customer_id UUID,
                    bank_account_id UUID, amount NUMERIC(19,4), currency_code VARCHAR(3),
                    status VARCHAR(32), created_at TIMESTAMPTZ, settled_at TIMESTAMPTZ);
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS processing_attempts (id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                    payment_request_id UUID, hop VARCHAR(32), outcome VARCHAR(16),
                    failure_reason VARCHAR(32), occurred_at TIMESTAMPTZ);
                """);

        jdbcTemplate.update("INSERT INTO customers (id, display_name) VALUES (?, ?)", customerId, "Test Customer");
        jdbcTemplate.update("INSERT INTO bank_accounts (id, owner_id, bank_identifier, account_number) VALUES (?, ?, ?, ?)",
            bankAccountId, customerId, "BANK-1", "ACC-1");
//        jdbcTemplate.update("""
//                INSERT INTO payment_requests (id, customer_id, bank_account_id, amount, currency_code,
//                    status, created_at, settled_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
//                """, paymentRequestId, customerId, bankAccountId, new BigDecimal("100.00"), "USD",
//            "SETTLED", Instant.now(), Instant.now());
//        jdbcTemplate.update("""
//                INSERT INTO processing_attempts (payment_request_id, hop, outcome, occurred_at)
//                VALUES (?, ?, ?, ?)
//                """, paymentRequestId, "API_GATEWAY", "SUCCESS", Instant.now());

        jdbcTemplate.update("""
        INSERT INTO payment_requests (id, customer_id, bank_account_id, amount, currency_code,
            status, created_at, settled_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """, paymentRequestId, customerId, bankAccountId, new BigDecimal("100.00"), "USD",
            "SETTLED", Timestamp.from(Instant.now()), Timestamp.from(Instant.now()));
        jdbcTemplate.update("""
        INSERT INTO processing_attempts (payment_request_id, hop, outcome, occurred_at)
        VALUES (?, ?, ?, ?)
        """, paymentRequestId, "API_GATEWAY", "SUCCESS", Timestamp.from(Instant.now()));
        EvidenceGraph graph = collector.collect(paymentRequestId.toString());

        assertThat(graph.size()).isEqualTo(2);
        assertThat(graph.all()).anySatisfy(e -> {
            PaymentRequestEvidence pr = (PaymentRequestEvidence) e;
            assertThat(pr.status()).isEqualTo("SETTLED");
        });
    }
}
