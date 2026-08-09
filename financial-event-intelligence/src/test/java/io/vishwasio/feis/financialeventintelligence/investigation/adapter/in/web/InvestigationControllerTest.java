package io.vishwasio.feis.financialeventintelligence.investigation.adapter.in.web;

import io.vishwasio.feis.financialeventintelligence.analysis.VerdictOutcome;
import io.vishwasio.feis.financialeventintelligence.conversation.Message;
import io.vishwasio.feis.financialeventintelligence.conversation.MessageRole;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationId;
import io.vishwasio.feis.financialeventintelligence.investigation.InvestigationNotFoundException;
import io.vishwasio.feis.financialeventintelligence.investigation.SubjectType;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.ConductInvestigationUseCase;
import io.vishwasio.feis.financialeventintelligence.investigation.port.in.InvestigationOutcome;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.InvestigationSnapshot;
import io.vishwasio.feis.financialeventintelligence.knowledgemodel.KnowledgeModel;
import io.vishwasio.feis.financialeventintelligence.analysis.Timeline;
import io.vishwasio.feis.financialeventintelligence.analysis.Verdict;
import io.vishwasio.feis.financialeventintelligence.evidence.EvidenceGraph;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InvestigationController.class)
class InvestigationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConductInvestigationUseCase useCase;

    private InvestigationOutcome sampleOutcome() {
        Timeline timeline = Timeline.from(EvidenceGraph.of(List.of()));
        Verdict verdict = new Verdict(VerdictOutcome.SETTLED_SUCCESSFULLY, "All hops succeeded.");
        KnowledgeModel model = new KnowledgeModel("summary", timeline, List.of(), List.of(), verdict, List.of());
        InvestigationSnapshot snapshot = InvestigationSnapshot.create(InvestigationId.generate(), model);
        return new InvestigationOutcome(snapshot, "AI generated report text");
    }

    @Test
    void conduct_returnsOutcomeFromUseCase() throws Exception {
        when(useCase.conduct(any())).thenReturn(sampleOutcome());

        mockMvc.perform(post("/api/v1/investigations")
                .contentType("application/json")
                .content("""
                                {"subjectType": "TRANSACTION", "subjectReference": "some-id"}
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.verdict").value("SETTLED_SUCCESSFULLY"))
            .andExpect(jsonPath("$.report").value("AI generated report text"));
    }

    @Test
    void get_withValidId_returnsOutcome() throws Exception {
        InvestigationOutcome outcome = sampleOutcome();
        when(useCase.getSnapshot(any())).thenReturn(outcome);

        mockMvc.perform(get("/api/v1/investigations/" + outcome.snapshot().investigationId().value()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.verdict").value("SETTLED_SUCCESSFULLY"));
    }

    @Test
    void get_withMalformedId_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/investigations/not-a-valid-uuid"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void get_withUnknownId_returnsNotFound() throws Exception {
        when(useCase.getSnapshot(any())).thenThrow(new InvestigationNotFoundException("not found"));

        mockMvc.perform(get("/api/v1/investigations/" + InvestigationId.generate().value()))
            .andExpect(status().isNotFound());
    }

    @Test
    void askFollowUp_returnsAnswer() throws Exception {
        InvestigationId id = InvestigationId.generate();
        when(useCase.askFollowUp(any())).thenReturn(
            Message.of(MessageRole.AI, "The answer is X.", List.of()));

        mockMvc.perform(post("/api/v1/investigations/" + id.value() + "/messages")
                .contentType("application/json")
                .content("""
                                {"question": "Why did it fail?"}
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.answer").value("The answer is X."));
    }
}
