package io.vishwasio.feis.trafficgenerator.generation.application;

import io.vishwasio.feis.trafficgenerator.generation.domain.event.GenerationEvent;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerationCommand;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerationResult;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceRecorder;
import io.vishwasio.feis.trafficgenerator.generation.port.out.EvidenceStore;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TrafficGenerationServiceTest {

    private final List<GenerationEvent> recordedEvents = new ArrayList<>();
    private final EvidenceRecorder recordingRecorder = recordedEvents::add;
    private boolean cleared = false;
    private final EvidenceStore trackingStore = () -> cleared = true;

    private final TrafficGenerationService service =
        new TrafficGenerationService(recordingRecorder, trackingStore);

    @Test
    void generate_withZeroFailureRate_allPaymentsSucceed() {
        GenerationCommand command = new GenerationCommand(10, 0.0, 42L, false);

        GenerationResult result = service.generate(command);

        assertThat(result.transactionsGenerated()).isEqualTo(10);
        assertThat(result.transactionsDeadLettered()).isEqualTo(0);
    }

    @Test
    void generate_recordsCustomerAndPaymentEvents() {
        GenerationCommand command = new GenerationCommand(5, 0.0, 1L, false);

        service.generate(command);

        assertThat(recordedEvents).isNotEmpty();
        assertThat(recordedEvents.stream().anyMatch(e -> e.getClass().getSimpleName().equals("CustomerCreated")))
            .isTrue();
        assertThat(recordedEvents.stream().anyMatch(e -> e.getClass().getSimpleName().equals("PaymentRequestCreated")))
            .isTrue();
    }

    @Test
    void generate_withClearExistingData_clearsStoreFirst() {
        GenerationCommand command = new GenerationCommand(1, 0.0, 1L, true);

        service.generate(command);

        assertThat(cleared).isTrue();
    }

    @Test
    void generate_isDeterministic_withSameSeed() {
        GenerationCommand command = new GenerationCommand(20, 0.3, 99L, false);

        GenerationResult first = service.generate(command);
        recordedEvents.clear();
        GenerationResult second = service.generate(command);

        assertThat(first.transactionsDeadLettered()).isEqualTo(second.transactionsDeadLettered());
    }

    @Test
    void clear_delegatesToEvidenceStore() {
        service.clear();

        assertThat(cleared).isTrue();
    }
}
