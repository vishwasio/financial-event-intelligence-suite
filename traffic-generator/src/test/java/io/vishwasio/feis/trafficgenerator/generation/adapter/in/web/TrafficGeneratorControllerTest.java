package io.vishwasio.feis.trafficgenerator.generation.adapter.in.web;

import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerateTrafficUseCase;
import io.vishwasio.feis.trafficgenerator.generation.port.in.GenerationResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJson;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrafficGeneratorController.class)
class TrafficGeneratorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GenerateTrafficUseCase generateTrafficUseCase;

    @Test
    void generate_returnsResultFromUseCase() throws Exception {
        when(generateTrafficUseCase.generate(any())).thenReturn(new GenerationResult(10, 0, 2));

        mockMvc.perform(post("/generate")
                .contentType("application/json")
                .content("""
                                {"transactionCount": 10, "failureRate": 0.2, "randomSeed": 42, "clearExistingData": false}
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.transactionsGenerated").value(10))
            .andExpect(jsonPath("$.transactionsDeadLettered").value(2));
    }

    @Test
    void generate_withInvalidTransactionCount_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/generate")
                .contentType("application/json")
                .content("""
                                {"transactionCount": 0, "failureRate": 0.2, "randomSeed": null, "clearExistingData": false}
                                """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void clear_callsUseCaseAndReturnsNoContent() throws Exception {
        mockMvc.perform(post("/clear"))
            .andExpect(status().isNoContent());

        verify(generateTrafficUseCase).clear();
    }
}
