package com.healthtracker.api;

import com.healthtracker.bmi.BmiCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void bmiCalculatesValueAndCategory() throws Exception {
        mvc.perform(post("/api/bmi")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"weightKg\":70,\"heightCm\":175}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bmi").value(22.9))
                .andExpect(jsonPath("$.category").value(BmiCategory.NORMAL.name()))
                .andExpect(jsonPath("$.disclaimer").isNotEmpty());
    }

    @Test
    void bmiRejectsInvalidInput() throws Exception {
        mvc.perform(post("/api/bmi")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"weightKg\":5,\"heightCm\":175}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void caloriesDailyNormReturnsBmrAndNorm() throws Exception {
        mvc.perform(post("/api/calories/daily-norm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gender\":\"MALE\",\"weightKg\":80,\"heightCm\":180,\"age\":25,\"activity\":\"MODERATE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bmr").value(1805))
                .andExpect(jsonPath("$.dailyNorm").value(2798));
    }

    @Test
    void caloriesTotalReturnsSumAndRemaining() throws Exception {
        mvc.perform(post("/api/calories/total")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"entries\":[450,650,300],\"dailyNorm\":2000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1400))
                .andExpect(jsonPath("$.remaining").value(600));
    }

    @Test
    void stepsSummaryReturnsProgress() throws Exception {
        mvc.perform(post("/api/steps/summary")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"entries\":[3000,4500],\"goal\":10000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(7500))
                .andExpect(jsonPath("$.progressPercent").value(75))
                .andExpect(jsonPath("$.goalReached").value(false))
                .andExpect(jsonPath("$.stepsToGoal").value(2500));
    }
}
