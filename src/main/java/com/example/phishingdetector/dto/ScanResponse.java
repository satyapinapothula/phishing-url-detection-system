package com.example.phishingdetector.dto;

import java.util.List;
import java.util.Map;

public class ScanResponse {

    private String url;
    private String prediction;
    private double confidence;
    private Map<String, Object> features;
    private List<String> explanation;

    public ScanResponse() {
    }

    public ScanResponse(String url, String prediction, double confidence,
                         Map<String, Object> features, List<String> explanation) {
        this.url = url;
        this.prediction = prediction;
        this.confidence = confidence;
        this.features = features;
        this.explanation = explanation;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPrediction() {
        return prediction;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public Map<String, Object> getFeatures() {
        return features;
    }

    public void setFeatures(Map<String, Object> features) {
        this.features = features;
    }

    public List<String> getExplanation() {
        return explanation;
    }

    public void setExplanation(List<String> explanation) {
        this.explanation = explanation;
    }
}