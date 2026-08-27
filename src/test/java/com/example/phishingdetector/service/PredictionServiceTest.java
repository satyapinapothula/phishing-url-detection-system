package com.example.phishingdetector.service;

import com.example.phishingdetector.entity.PredictionHistory;
import com.example.phishingdetector.feature.FeatureExtractor;
import com.example.phishingdetector.feature.UrlFeatures;
import com.example.phishingdetector.ml.PredictionResult;
import com.example.phishingdetector.repository.PredictionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {

    @Mock
    private FeatureExtractor featureExtractor;

    @Mock
    private MLPredictionService mlPredictionService;

    @Mock
    private ExplanationService explanationService;

    @Mock
    private PredictionHistoryRepository historyRepository;

    private PredictionService predictionService;

    @BeforeEach
    void setUp() {
        predictionService = new PredictionService(
                featureExtractor, mlPredictionService, explanationService, historyRepository);
    }

    @Test
    void scanOrchestratesExtractionPredictionExplanationAndPersistsHistory() {
        String url = "https://example.com";
        UrlFeatures features = new UrlFeatures(
                20, 11, 0, 1, 0, 0, 0, 0,
                true, false, false, 0, false, 0, false
        );
        PredictionResult predictionResult = new PredictionResult("SAFE", 92.5);
        List<String> explanation = List.of("No strongly suspicious indicators were found in this URL's structure.");

        when(featureExtractor.extract(url)).thenReturn(features);
        when(mlPredictionService.predict(features)).thenReturn(predictionResult);
        when(explanationService.explain(features)).thenReturn(explanation);

        PredictionService.ScanOutcome outcome = predictionService.scan(url);

        assertEquals(features, outcome.getFeatures());
        assertEquals(predictionResult, outcome.getPredictionResult());
        assertEquals(explanation, outcome.getExplanation());

        ArgumentCaptor<PredictionHistory> captor = ArgumentCaptor.forClass(PredictionHistory.class);
        verify(historyRepository).save(captor.capture());

        PredictionHistory saved = captor.getValue();
        assertEquals(url, saved.getUrl());
        assertEquals(com.example.phishingdetector.entity.PredictionResult.SAFE, saved.getPrediction());
        assertEquals(92.5, saved.getConfidence());
        assertEquals(20, saved.getUrlLength());
    }

    @Test
    void scanPersistsHistoryEvenWhenPredictionIsPhishing() {
        String url = "http://malicious-example.com/login";
        UrlFeatures features = new UrlFeatures(
                34, 20, 5, 2, 1, 0, 0, 0,
                false, false, false, 1, false, 0, false
        );
        PredictionResult predictionResult = new PredictionResult("PHISHING", 87.0);

        when(featureExtractor.extract(url)).thenReturn(features);
        when(mlPredictionService.predict(features)).thenReturn(predictionResult);
        when(explanationService.explain(features)).thenReturn(List.of("URL does not use HTTPS."));

        predictionService.scan(url);

        ArgumentCaptor<PredictionHistory> captor = ArgumentCaptor.forClass(PredictionHistory.class);
        verify(historyRepository).save(captor.capture());
        assertEquals(com.example.phishingdetector.entity.PredictionResult.PHISHING, captor.getValue().getPrediction());
    }

    @Test
    void scanCallsFeatureExtractorOnlyOnce() {
        String url = "https://example.com";
        UrlFeatures features = new UrlFeatures(
                20, 11, 0, 1, 0, 0, 0, 0,
                true, false, false, 0, false, 0, false
        );
        when(featureExtractor.extract(url)).thenReturn(features);
        when(mlPredictionService.predict(any())).thenReturn(new PredictionResult("SAFE", 90.0));
        when(explanationService.explain(any())).thenReturn(List.of("No strongly suspicious indicators were found in this URL's structure."));

        predictionService.scan(url);

        verify(featureExtractor).extract(url);
    }
}