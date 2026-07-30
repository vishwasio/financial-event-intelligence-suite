package io.vishwasio.feis.trafficgenerator.generation.port.out;

/**
 * Outbound port for clearing previously recorded evidence, supporting
 * POST /clear. Currently backed only by the durable relational store
 * (PostgreSQL) — clearing Kafka topic data, log files, and traces is
 * not yet implemented and is a known follow-up.
 */
public interface EvidenceStore {

    void clearAll();
}
