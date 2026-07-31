package io.vishwasio.feis.financialeventintelligence.evidence;

/**
 * Outbound port for collecting evidence about a resolved subject.
 * Implementations read historical data in read-only mode — this
 * module never writes to the underlying store.
 */
public interface EvidenceCollector {

    EvidenceGraph collect(String subjectReference);
}
