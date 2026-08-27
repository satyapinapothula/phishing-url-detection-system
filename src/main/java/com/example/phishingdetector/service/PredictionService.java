package com.example.phishingdetector.service;

import com.example.phishingdetector.entity.PredictionHistory;
import com.example.phishingdetector.feature.FeatureExtractor;
import com.example.phishingdetector.feature.UrlFeatures;
import com.example.phishingdetector.ml.PredictionResult;
import com.example.phishingdetector.repository.PredictionHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PredictionService {

    private final FeatureExtractor featureExtractor;
    private final MLPredictionService mlPredictionService;
    private final ExplanationService explanationService;
    private final PredictionHistoryRepository historyRepository;

    public PredictionService(FeatureExtractor featureExtractor,
                              MLPredictionService mlPredictionService,
                              ExplanationService explanationService,
                              PredictionHistoryRepository historyRepository) {
        this.featureExtractor = featureExtractor;
        this.mlPredictionService = mlPredictionService;
        this.explanationService = explanationService;
        this.historyRepository = historyRepository;
    }

    public ScanOutcome scan(String url) {
        UrlFeatures features = featureExtractor.extract(url);
        PredictionResult predictionResult = mlPredictionService.predict(features);
        List<String> explanation = explanationService.explain(features);

        saveHistory(url, features, predictionResult);

        return new ScanOutcome(features, predictionResult, explanation);
    }

    private void saveHistory(String url, UrlFeatures features, PredictionResult predictionResult) {
        com.example.phishingdetector.entity.PredictionResult predictionEnum =
                com.example.phishingdetector.entity.PredictionResult.valueOf(predictionResult.getLabel());

        PredictionHistory history = new PredictionHistory(
                url,
                predictionEnum,
                predictionResult.getConfidence(),
                features.getUrlLength(),
                features.getDomainLength(),
                features.getPathLength(),
                features.getDotCount(),
                features.getHyphenCount(),
                features.getDigitCount(),
                features.getSpecialCharCount(),
                features.getSubdomainCount(),
                features.isHttpsPresent(),
                features.isIpAddressUsed(),
                features.isAtSymbolPresent(),
                features.getSuspiciousKeywordCount(),
                features.isUrlShortenerUsed(),
                features.getQueryParamCount(),
                features.isSuspiciousDomainPattern()
        );

        historyRepository.save(history);
    }

    public static class ScanOutcome {
        private final UrlFeatures features;
        private final PredictionResult predictionResult;
        private final List<String> explanation;

        public ScanOutcome(UrlFeatures features, PredictionResult predictionResult, List<String> explanation) {
            this.features = features;
            this.predictionResult = predictionResult;
            this.explanation = explanation;
        }

        public UrlFeatures getFeatures() {
            return features;
        }

        public PredictionResult getPredictionResult() {
            return predictionResult;
        }

        public List<String> getExplanation() {
            return explanation;
        }
    }
}