package com.example.phishingdetector.ml;

public class PredictionResult {

    private final String label;
    private final double confidence;

    public PredictionResult(String label, double confidence) {
        this.label = label;
        this.confidence = confidence;
    }

    public String getLabel() {
        return label;
    }

    public double getConfidence() {
        return confidence;
    }
}