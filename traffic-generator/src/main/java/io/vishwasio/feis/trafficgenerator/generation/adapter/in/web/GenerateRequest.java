package io.vishwasio.feis.trafficgenerator.generation.adapter.in.web;

public record GenerateRequest(int transactionCount, double failureRate, Long randomSeed,
                              boolean clearExistingData) {
}
