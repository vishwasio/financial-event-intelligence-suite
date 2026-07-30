package io.vishwasio.feis.trafficgenerator.generation.adapter.in.web;

import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerateTrafficUseCase;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerationCommand;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerationResult;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TrafficGeneratorController {

    private final GenerateTrafficUseCase generateTrafficUseCase;

    public TrafficGeneratorController(GenerateTrafficUseCase generateTrafficUseCase) {
        this.generateTrafficUseCase = generateTrafficUseCase;
    }

    @PostMapping("/generate")
    public GenerateResponse generate(@RequestBody GenerateRequest request) {
        GenerationCommand command = new GenerationCommand(request.transactionCount(), request.failureRate(),
            request.randomSeed(), request.clearExistingData());
        GenerationResult result = generateTrafficUseCase.generate(command);
        return new GenerateResponse(result.transactionsGenerated(), result.transactionsFailed(),
            result.transactionsDeadLettered());
    }

    @PostMapping("/clear")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear() {
        generateTrafficUseCase.clear();
    }
}
