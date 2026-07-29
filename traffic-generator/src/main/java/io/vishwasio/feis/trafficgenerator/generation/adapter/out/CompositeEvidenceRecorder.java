package io.vishwasio.feis.trafficgenerator.generation.adapter.out;

import io.vishwasio.feis.trafficgenerator.generation.domain.event.GenerationEvent;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * The sole Spring-managed {@link EvidenceRecorder}. Fans each
 * {@link GenerationEvent} out to every configured sink adapter
 * (logging, PostgreSQL, Kafka, OpenTelemetry).
 *
 * <p>Best-effort: each sink's failure is caught and logged
 * independently. One sink being unavailable (e.g. Kafka down)
 * neither aborts the others nor propagates back to the caller —
 * recording evidence should never block the simulated business
 * operation that triggered it.
 */
public class CompositeEvidenceRecorder implements EvidenceRecorder {

    private static final Logger log = LoggerFactory.getLogger(CompositeEvidenceRecorder.class);

    private final List<EvidenceRecorder> delegates;

    public CompositeEvidenceRecorder(List<EvidenceRecorder> delegates) {
        this.delegates = List.copyOf(delegates);
    }

    @Override
    public void record(GenerationEvent event) {
        for (EvidenceRecorder delegate : delegates) {
            try {
                delegate.record(event);
            } catch (Exception ex) {
                log.error("Evidence sink {} failed to record {}: {}",
                    delegate.getClass().getSimpleName(), event.getClass().getSimpleName(), ex.getMessage(), ex);
            }
        }
    }
}
