package io.vishwasio.feis.financialeventintelligence.investigation;

/**
 * Thrown when a requested investigation (or its snapshot/conversation)
 * does not exist. Distinct from IllegalArgumentException, which
 * signals malformed input — this signals a missing resource,
 * mapped to 404 rather than 400 at the web layer.
 */
public class InvestigationNotFoundException extends RuntimeException {

    public InvestigationNotFoundException(String message) {
        super(message);
    }
}
