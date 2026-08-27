package com.example.phishingdetector.ml;

import com.example.phishingdetector.feature.FeatureExtractor;
import com.example.phishingdetector.feature.UrlFeatures;
import org.tribuo.DataSource;
import org.tribuo.Example;
import org.tribuo.MutableDataset;
import org.tribuo.classification.Label;
import org.tribuo.classification.LabelFactory;
import org.tribuo.evaluation.TrainTestSplitter;
import org.tribuo.datasource.ListDataSource;
import org.tribuo.provenance.SimpleDataSourceProvenance;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads dataset/urls_clean.csv, runs each URL through our own
 * FeatureExtractor, and builds Tribuo train/test datasets ready for training.
 * Standalone utility - not a Spring bean, runs offline during model training.
 */
public class DatasetLoader {

    private final FeatureExtractor featureExtractor = new FeatureExtractor();
    private final UrlExampleConverter converter = new UrlExampleConverter();

    public static class Split {
        public final MutableDataset<Label> trainData;
        public final MutableDataset<Label> testData;

        public Split(MutableDataset<Label> trainData, MutableDataset<Label> testData) {
            this.trainData = trainData;
            this.testData = testData;
        }
    }

    public Split loadAndSplit(String csvPath, double trainFraction) throws IOException {
        LabelFactory labelFactory = new LabelFactory();
        List<Example<Label>> examples = loadExamples(csvPath);

        DataSource<Label> fullSource = new ListDataSource<>(
                examples, labelFactory,
                new SimpleDataSourceProvenance("urls_clean.csv", labelFactory)
        );

        TrainTestSplitter<Label> splitter = new TrainTestSplitter<>(fullSource, trainFraction, 42L);

        MutableDataset<Label> trainData = new MutableDataset<>(splitter.getTrain());
        MutableDataset<Label> testData = new MutableDataset<>(splitter.getTest());

        return new Split(trainData, testData);
    }

    private List<Example<Label>> loadExamples(String csvPath) throws IOException {
        List<Example<Label>> examples = new ArrayList<>();
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(csvPath))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                int lastComma = line.lastIndexOf(',');
                if (lastComma < 0) {
                    skipped++;
                    continue;
                }

                String rawUrl = unquote(line.substring(0, lastComma).trim());
                String label = line.substring(lastComma + 1).trim();

                String normalizedUrl = rawUrl.startsWith("http://") || rawUrl.startsWith("https://")
                        ? rawUrl
                        : "https://" + rawUrl;

                try {
                    UrlFeatures features = featureExtractor.extract(normalizedUrl);
                    examples.add(converter.toExample(features, label));
                } catch (Exception e) {
                    skipped++;
                }
            }
        }

        System.out.println("Loaded " + examples.size() + " examples, skipped " + skipped);
        return examples;
    }

    private String unquote(String value) {
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
            return value.substring(1, value.length() - 1).replace("\"\"", "\"");
        }
        return value;
    }
}