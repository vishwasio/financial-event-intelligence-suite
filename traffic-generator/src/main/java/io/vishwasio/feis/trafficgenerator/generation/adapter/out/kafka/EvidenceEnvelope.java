package io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka;

import io.vishwasio.feis.trafficgenerator.generation.domain.event.GenerationEvent;

/**
 * Wraps a GenerationEvent with its type name so consumers can
 * deserialize without depending on this module's class hierarchy.
 */
public record EvidenceEnvelope(String eventType, GenerationEvent event) {
}
