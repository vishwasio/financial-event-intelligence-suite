package io.vishwasio.feis.trafficgenerator.generation.adapter.out;

import io.vishwasio.feis.trafficgenerator.generation.domain.CustomerId;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.GenerationEvent;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThat;

class CompositeEvidenceRecorderTest {

    @Test
    void record_callsAllDelegates() {
        AtomicInteger callCount = new AtomicInteger();
        EvidenceRecorder delegate1 = e -> callCount.incrementAndGet();
        EvidenceRecorder delegate2 = e -> callCount.incrementAndGet();
        CompositeEvidenceRecorder composite = new CompositeEvidenceRecorder(List.of(delegate1, delegate2));

        composite.record(sampleEvent());

        assertThat(callCount.get()).isEqualTo(2);
    }

    @Test
    void record_oneDelegateFails_othersStillRun() {
        AtomicInteger successfulCalls = new AtomicInteger();
        EvidenceRecorder failing = e -> {
            throw new RuntimeException("simulated sink failure");
        };
        EvidenceRecorder succeeding = e -> successfulCalls.incrementAndGet();
        CompositeEvidenceRecorder composite = new CompositeEvidenceRecorder(List.of(failing, succeeding));

        assertThatCode(() -> composite.record(sampleEvent())).doesNotThrowAnyException();
        assertThat(successfulCalls.get()).isEqualTo(1);
    }

    private GenerationEvent sampleEvent() {
        return new CustomerCreated(CustomerId.generate(), "Jordan Ellis", Instant.now());
    }
}
