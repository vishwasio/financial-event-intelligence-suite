package io.vishwasio.feis.financialeventintelligence.evidence;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EvidenceGraphTest {

    @Test
    void of_createsGraphWithGivenEvidence() {
        PaymentRequestEvidence evidence = samplePaymentRequestEvidence();

        EvidenceGraph graph = EvidenceGraph.of(List.of(evidence));

        assertThat(graph.size()).isEqualTo(1);
        assertThat(graph.isEmpty()).isFalse();
        assertThat(graph.all()).containsExactly(evidence);
    }

    @Test
    void of_withEmptyList_createsEmptyGraph() {
        EvidenceGraph graph = EvidenceGraph.of(List.of());

        assertThat(graph.isEmpty()).isTrue();
        assertThat(graph.size()).isEqualTo(0);
    }

    @Test
    void all_isUnmodifiable() {
        EvidenceGraph graph = EvidenceGraph.of(List.of(samplePaymentRequestEvidence()));

        assertThatThrownBy(() -> graph.all().add(samplePaymentRequestEvidence()))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    private PaymentRequestEvidence samplePaymentRequestEvidence() {
        return new PaymentRequestEvidence(EvidenceId.generate(), UUID.randomUUID(), UUID.randomUUID(),
            UUID.randomUUID(), BigDecimal.TEN, "USD", "SETTLED", Instant.now(), Instant.now());
    }
}
