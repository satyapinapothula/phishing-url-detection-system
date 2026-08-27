package com.example.phishingdetector.controller;

import com.example.phishingdetector.feature.UrlFeatures;
import com.example.phishingdetector.ml.PredictionResult;
import com.example.phishingdetector.service.PredictionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ScanController.class)
class ScanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PredictionService predictionService;

    @Test
    void validUrlReturns200WithExpectedShape() throws Exception {
        UrlFeatures features = new UrlFeatures(
                20, 11, 0, 1, 0, 0, 0, 0,
                true, false, false, 0, false, 0, false
        );
        PredictionResult predictionResult = new PredictionResult("SAFE", 90.0);
        List<String> explanation = List.of("No strongly suspicious indicators were found in this URL's structure.");

        when(predictionService.scan("https://example.com"))
                .thenReturn(new PredictionService.ScanOutcome(features, predictionResult, explanation));

        mockMvc.perform(post("/api/scan")
                        .contentType("application/json")
                        .content("{\"url\": \"https://example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://example.com"))
                .andExpect(jsonPath("$.prediction").value("SAFE"))
                .andExpect(jsonPath("$.confidence").value(90.0))
                .andExpect(jsonPath("$.features.urlLength").value(20))
                .andExpect(jsonPath("$.explanation[0]").value("No strongly suspicious indicators were found in this URL's structure."));
    }

    @Test
    void blankUrlReturns400WithValidationMessage() throws Exception {
        mockMvc.perform(post("/api/scan")
                        .contentType("application/json")
                        .content("{\"url\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("URL must not be blank"));
    }

    @Test
    void missingSchemeReturns400WithInvalidUrlMessage() throws Exception {
        mockMvc.perform(post("/api/scan")
                        .contentType("application/json")
                        .content("{\"url\": \"not-a-url\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("URL must start with http:// or https://"));
    }

    @Test
    void malformedUriReturns400WithFormatMessage() throws Exception {
        mockMvc.perform(post("/api/scan")
                        .contentType("application/json")
                        .content("{\"url\": \"https://exa mple.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("URL is not a valid URL format"));
    }

    @Test
    void urlExceedingMaxLengthReturns400() throws Exception {
        String longUrl = "https://example.com/" + "a".repeat(2050);

        mockMvc.perform(post("/api/scan")
                        .contentType("application/json")
                        .content("{\"url\": \"" + longUrl + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}