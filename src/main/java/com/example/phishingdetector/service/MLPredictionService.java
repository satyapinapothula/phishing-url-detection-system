package com.example.phishingdetector.service;

import com.example.phishingdetector.feature.UrlFeatures;
import com.example.phishingdetector.ml.PredictionResult;
import com.example.phishingdetector.ml.UrlExampleConverter;
import org.springframework.stereotype.Service;
import org.tribuo.Example;
import org.tribuo.Model;
import org.tribuo.Prediction;
import org.tribuo.classification.Label;

@Service
public class MLPredictionService {

    private final Model<Label> model;
    private final UrlExampleConverter converter;

    public MLPredictionService(Model<Label> model, UrlExampleConverter converter) {
        this.model = model;
        this.converter = converter;
    }
    public PredictionResult predict(UrlFeatures features) {
        Example<Label> example = converter.toPredictionExample(features);
        Prediction<Label> prediction = model.predict(example);

        Label predictedLabel = prediction.getOutput();
        double confidencePercent = predictedLabel.getScore() * 100.0;

        return new PredictionResult(predictedLabel.getLabel(), confidencePercent);
    }
}
