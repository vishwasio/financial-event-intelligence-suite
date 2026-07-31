package io.vishwasio.feis.financialeventintelligence.evidence;

import java.time.Instant;

/**
 * A single fact read from the historical data traffic-generator
 * produced. Financial Event Intelligence only ever reads these —
 * never modifies them, per the immutable-evidence principle.
 *
 * <p>Sealed so analysis code can pattern-match exhaustively over
 * evidence types.
 */
public sealed interface Evidence
    permits CustomerEvidence, BankAccountEvidence, PaymentRequestEvidence, ProcessingAttemptEvidence {

    EvidenceId id();

    Instant occurredAt();
}
