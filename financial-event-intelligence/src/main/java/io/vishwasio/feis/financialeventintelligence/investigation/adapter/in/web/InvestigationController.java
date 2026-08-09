package io.vishwasio.feis.financialeventintelligence.investigation.adapter.in.web;

import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.AskFollowUpQuestionCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationCommand;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationUseCase;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.InvestigationOutcome;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/investigations")
public class InvestigationController {

    private final ConductInvestigationUseCase useCase;

    public InvestigationController(ConductInvestigationUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public InvestigationResponse conduct(@RequestBody InvestigationRequest request) {
        ConductInvestigationCommand command = new ConductInvestigationCommand(
            request.subjectType(), request.subjectReference());
        InvestigationOutcome outcome = useCase.conduct(command);
        return InvestigationResponse.from(outcome);
    }

    @GetMapping("/{id}")
    public InvestigationResponse get(@PathVariable("id") String id) {
        InvestigationId investigationId = InvestigationId.of(UUID.fromString(id));
        InvestigationOutcome outcome = useCase.getSnapshot(investigationId);
        return InvestigationResponse.from(outcome);
    }

    @PostMapping("/{id}/messages")
    public FollowUpResponse askFollowUp(@PathVariable("id") String id, @RequestBody FollowUpRequest request) {
        InvestigationId investigationId = InvestigationId.of(UUID.fromString(id));
        Message answer = useCase.askFollowUp(new AskFollowUpQuestionCommand(investigationId, request.question()));
        return FollowUpResponse.from(answer);
    }
}
