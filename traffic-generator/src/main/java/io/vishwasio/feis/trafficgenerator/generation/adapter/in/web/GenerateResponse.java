package io.vishwasio.feis.trafficgenerator.generation.adapter.in.web;

public record GenerateResponse(int transactionsGenerated, int transactionsFailed,
                               int transactionsDeadLettered) {
}
