package com.dairy.prediction.entity;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CowSerializationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void cowSerializationDoesNotIncludePredictionBackReference() throws Exception {
        Cow cow = new Cow();
        cow.setCowId("HF-2024-089");
        cow.setPredictedMilkYield(28.5);

        MilkYieldPrediction prediction = new MilkYieldPrediction();
        prediction.setId(1L);
        prediction.setCow(cow);
        prediction.setPredictionTime(LocalDateTime.of(2026, 6, 29, 20, 56));
        prediction.setPredictedMilkYield(28.5);
        prediction.setStatus(MilkYieldPrediction.PredictionStatus.NORMAL);
        cow.getPredictions().add(prediction);

        String json = objectMapper.writeValueAsString(cow);

        assertThat(json).contains("\"cowId\":\"HF-2024-089\"");
        assertThat(json).contains("\"predictedMilkYield\":28.5");
        assertThat(json).doesNotContain("predictions");
    }
}
