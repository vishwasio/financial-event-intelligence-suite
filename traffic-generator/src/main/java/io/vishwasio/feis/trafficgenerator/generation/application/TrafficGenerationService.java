package io.vishwasio.feis.trafficgenerator.generation.application;

import io.vishwasio.feis.trafficgenerator.generation.domain.BankAccount;
import io.vishwasio.feis.trafficgenerator.generation.domain.Customer;
import io.vishwasio.feis.trafficgenerator.generation.domain.FailureReason;
import io.vishwasio.feis.trafficgenerator.generation.domain.PaymentAmount;
import io.vishwasio.feis.trafficgenerator.generation.domain.PaymentRequest;
import io.vishwasio.feis.trafficgenerator.generation.domain.PaymentRequestStatus;
import io.vishwasio.feis.trafficgenerator.generation.domain.ProcessingAttempt;
import io.vishwasio.feis.trafficgenerator.generation.domain.ProcessingHop;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.BankAccountCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestCreated;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.ProcessingAttemptRecorded;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.PaymentRequestStatusChanged;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerateTrafficUseCase;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerationCommand;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerationResult;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceStore;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implements {@link GenerateTrafficUseCase}: simulates a pool of
 * customers/accounts, then generates payment requests that either
 * succeed straight through the pipeline or are injected with a
 * failure at a random hop, retrying up to {@link PaymentRequest#MAX_RETRIES_PER_HOP}
 * times before naturally dead-lettering via PaymentRequest's own
 * state machine.
 */
public class TrafficGenerationService implements GenerateTrafficUseCase {

    private static final List<ProcessingHop> PIPELINE = List.of(
        ProcessingHop.API_GATEWAY, ProcessingHop.PAYMENT_PROCESSOR,
        ProcessingHop.PAYMENT_GATEWAY, ProcessingHop.BANK_ADAPTER);
    private static final List<FailureReason> FAILURE_REASONS = List.of(FailureReason.values());
    private static final double RETRY_RECOVERY_CHANCE = 0.5;

    private final EvidenceRecorder evidenceRecorder;
    private final EvidenceStore evidenceStore;

    public TrafficGenerationService(EvidenceRecorder evidenceRecorder, EvidenceStore evidenceStore) {
        this.evidenceRecorder = evidenceRecorder;
        this.evidenceStore = evidenceStore;
    }

    @Override
    public GenerationResult generate(GenerationCommand command) {
        if (command.clearExistingData()) {
            evidenceStore.clearAll();
        }

        Random random = command.seed().map(Random::new).orElseGet(Random::new);

        int poolSize = Math.max(5, command.transactionCount() / 10);
        List<BankAccount> accountPool = createCustomerAndAccountPool(poolSize, random);

        int generated = 0;
        int deadLettered = 0;

        for (int i = 0; i < command.transactionCount(); i++) {
            BankAccount account = accountPool.get(random.nextInt(accountPool.size()));
            PaymentRequest request = createPaymentRequest(account, random);

            boolean isFailureCandidate = random.nextDouble() < command.failureRate();
            simulatePipeline(request, isFailureCandidate, random);

            generated++;
            if (request.status() == PaymentRequestStatus.DEAD_LETTERED) {
                deadLettered++;
            }
        }

        return new GenerationResult(generated, 0, deadLettered);
    }

    @Override
    public void clear() {
        evidenceStore.clearAll();
    }

    private List<BankAccount> createCustomerAndAccountPool(int poolSize, Random random) {
        List<BankAccount> pool = new ArrayList<>(poolSize);
        for (int i = 0; i < poolSize; i++) {
            Customer customer = Customer.of("Customer-" + (i + 1));
            evidenceRecorder.record(new CustomerCreated(customer.id(), customer.displayName(), Instant.now()));

            BankAccount account = BankAccount.of(customer.id(), "BANK-" + (1 + random.nextInt(5)),
                "ACC-" + (100000 + random.nextInt(900000)));
            evidenceRecorder.record(new BankAccountCreated(account.id(), account.ownerId(),
                account.bankIdentifier(), account.accountNumber(), Instant.now()));

            pool.add(account);
        }
        return pool;
    }

    private PaymentRequest createPaymentRequest(BankAccount account, Random random) {
        BigDecimal amount = BigDecimal.valueOf(10 + random.nextInt(990))
            .add(BigDecimal.valueOf(random.nextInt(100), 2));
        PaymentRequest request = PaymentRequest.create(account.ownerId(), account.id(),
            PaymentAmount.of(amount, "USD"));

        evidenceRecorder.record(new PaymentRequestCreated(request.id(), request.customerId(),
            request.bankAccountId(), request.amount(), Instant.now()));

        request.startProcessing();
        return request;
    }

    private void simulatePipeline(PaymentRequest request, boolean isFailureCandidate, Random random) {
        int failingHopIndex = isFailureCandidate ? random.nextInt(PIPELINE.size()) : -1;

        while (request.status() == PaymentRequestStatus.PROCESSING) {
            ProcessingHop hop = request.currentHop();
            int hopIndex = PIPELINE.indexOf(hop);

            boolean shouldFailThisAttempt = isFailureCandidate && hopIndex == failingHopIndex
                && random.nextDouble() >= RETRY_RECOVERY_CHANCE;

            ProcessingAttempt attempt = shouldFailThisAttempt
                ? ProcessingAttempt.failure(hop, FAILURE_REASONS.get(random.nextInt(FAILURE_REASONS.size())))
                : ProcessingAttempt.success(hop);

            request.recordAttempt(attempt);
            evidenceRecorder.record(new ProcessingAttemptRecorded(request.id(), attempt));
        }

        evidenceRecorder.record(new PaymentRequestStatusChanged(request.id(), request.status(), Instant.now()));
    }
}
