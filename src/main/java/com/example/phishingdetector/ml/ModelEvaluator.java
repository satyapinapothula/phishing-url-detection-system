package com.example.phishingdetector.ml;

import org.tribuo.Model;
import org.tribuo.MutableDataset;
import org.tribuo.classification.Label;
import org.tribuo.classification.evaluation.LabelEvaluation;
import org.tribuo.classification.evaluation.LabelEvaluator;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Path;

/**
 * Evaluates both the original models (trained on urls_clean.csv) and the
 * v2 models (trained on urls_clean_v2.csv, augmented with Tranco root-domain
 * SAFE examples), each against its own matching held-out test split.
 */
public class ModelEvaluator {

    private static final String MODELS_DIR = "models";

    public static void main(String[] args) throws Exception {
        DatasetLoader loader = new DatasetLoader();

        System.out.println("################ ORIGINAL DATASET (urls_clean.csv) ################");
        DatasetLoader.Split originalSplit = loader.loadAndSplit("dataset/urls_clean.csv", 0.8);
        System.out.println("Test examples: " + originalSplit.testData.size() + "\n");
        evaluate("Logistic Regression (original)", "logistic_regression.model", originalSplit.testData);
        evaluate("Decision Tree (original)", "decision_tree.model", originalSplit.testData);
        evaluate("Random Forest (original)", "random_forest.model", originalSplit.testData);

        System.out.println("################ AUGMENTED DATASET (urls_clean_v2.csv) ################");
        DatasetLoader.Split v2Split = loader.loadAndSplit("dataset/urls_clean_v2.csv", 0.8);
        System.out.println("Test examples: " + v2Split.testData.size() + "\n");
        evaluate("Logistic Regression (v2)", "logistic_regression_v2.model", v2Split.testData);
        evaluate("Decision Tree (v2)", "decision_tree_v2.model", v2Split.testData);
        evaluate("Random Forest (v2)", "random_forest_v2.model", v2Split.testData);
    }

    @SuppressWarnings("unchecked")
    private static void evaluate(String name, String filename, MutableDataset<Label> testData) throws IOException, ClassNotFoundException {
        Path path = Path.of(MODELS_DIR, filename);
        Model<Label> model;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path.toFile()))) {
            model = (Model<Label>) ois.readObject();
        }

        LabelEvaluator evaluator = new LabelEvaluator();
        LabelEvaluation evaluation = evaluator.evaluate(model, testData);

        System.out.println("=== " + name + " ===");
        System.out.println(evaluation.toString());
        System.out.println("Confusion Matrix:");
        System.out.println(evaluation.getConfusionMatrix().toString());
        System.out.println();
    }
}