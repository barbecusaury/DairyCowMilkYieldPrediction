package com.dairy.prediction.controller;

import com.dairy.prediction.dto.PredictionResponseDTO;
import com.dairy.prediction.service.MilkYieldTrendService;
import com.dairy.prediction.service.PredictionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {PredictionController.class, MilkYieldTrendController.class})
class PredictionRouteMappingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PredictionService predictionService;

    @MockBean
    private MilkYieldTrendService milkYieldTrendService;

    @Test
    void predictionCowRouteUsesPredictionController() throws Exception {
        PredictionResponseDTO dto = new PredictionResponseDTO();
        dto.setId(1L);
        dto.setCowId("HF-2024-089");
        dto.setPredictionTime(LocalDateTime.of(2026, 6, 29, 20, 56));
        dto.setPredictedMilkYield(28.5);

        when(predictionService.getPredictionsByCowId("HF-2024-089"))
                .thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/api/predictions/cow/HF-2024-089"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cowId").value("HF-2024-089"))
                .andExpect(jsonPath("$[0].predictedMilkYield").value(28.5));

        verify(predictionService).getPredictionsByCowId("HF-2024-089");
        verifyNoInteractions(milkYieldTrendService);
    }

    @Test
    void trendPredictionRouteUsesMilkTrendController() throws Exception {
        when(milkYieldTrendService.getRecentTrendsByCow(anyLong(), eq(12)))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/milk-trends/predictions/cow/HF-2024-089"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cowId").value("HF-2024-089"))
                .andExpect(jsonPath("$[0].predictedMilkYield").exists());

        verify(milkYieldTrendService).getRecentTrendsByCow(2024089L, 12);
        verifyNoInteractions(predictionService);
    }
}

