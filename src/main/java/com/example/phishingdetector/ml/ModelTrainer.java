package com.example.phishingdetector.ml;

import org.tribuo.Model;
import org.tribuo.MutableDataset;
import org.tribuo.classification.Label;
import org.tribuo.classification.dtree.CARTClassificationTrainer;
import org.tribuo.classification.ensemble.ClassificationEnsembleOptions;
import org.tribuo.classification.sgd.linear.LinearSGDTrainer;
import org.tribuo.classification.sgd.objectives.LogMulticlass;
import org.tribuo.common.tree.RandomForestTrainer;
import org.tribuo.ensemble.BaggingTrainer;
import org.tribuo.math.optimisers.AdaGrad;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Trains 3 candidate classification models on the same train split and
 * saves each to disk under models/. Phase 8 loads and evaluates all 3
 * on the held-out test split to pick a winner based on real metrics.
 */
public class ModelTrainer {

    private static final String MODELS_DIR = "models";

    public static void main(String[] args) throws IOException {
        DatasetLoader loader = new DatasetLoader();
        DatasetLoader.Split split = loader.loadAndSplit("dataset/urls_clean_v2.csv", 0.8);
        MutableDataset<Label> trainData = split.trainData;
        System.out.println("Training examples: " + trainData.size());
        System.out.println("Test examples: " + split.testData.size());

        Files.createDirectories(Path.of(MODELS_DIR));

        // Candidate 1: Logistic Regression (linear model, trained via SGD)
        LinearSGDTrainer logisticTrainer = new LinearSGDTrainer(
                new LogMulticlass(),   // logistic loss -> logistic regression
                new AdaGrad(0.1),      // gradient optimizer
                20,                    // epochs
                trainData.size(),      // logging interval (log once per epoch's worth)
                1L                     // trainer seed
        );
        Model<Label> logisticModel = logisticTrainer.train(trainData);
        saveModel(logisticModel, "logistic_regression_v2.model");
        System.out.println("Trained: Logistic Regression");

        // Candidate 2: Single Decision Tree (CART)
        CARTClassificationTrainer treeTrainer = new CARTClassificationTrainer();
        Model<Label> treeModel = treeTrainer.train(trainData);
        saveModel(treeModel, "decision_tree_v2.model");
        System.out.println("Trained: Decision Tree");

     // Candidate 3: Random Forest (bagged ensemble of CART trees)
        // fractionFeaturesInSplit = 0.5 -> each tree only considers a random
        // half of the 15 features at each split. This decorrelates the trees
        // from one another, which is what distinguishes a Random Forest from
        // plain bagging of identical trees.
        CARTClassificationTrainer forestBaseLearner = new CARTClassificationTrainer(
                8,      // maxDepth per tree
                0.5f,   // fractionFeaturesInSplit
                1L      // seed
        );
        RandomForestTrainer<Label> forestTrainer = new RandomForestTrainer<>(
                forestBaseLearner,
                new org.tribuo.classification.ensemble.VotingCombiner(),
                100 // number of trees
        );
        Model<Label> forestModel = forestTrainer.train(trainData);
        saveModel(forestModel, "random_forest_v2.model");
        System.out.println("Trained: Random Forest");

        System.out.println("All 3 models trained and saved to " + MODELS_DIR + "/");
    }

    private static void saveModel(Model<Label> model, String filename) throws IOException {
        Path path = Path.of(MODELS_DIR, filename);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
            oos.writeObject(model);
        }
    }
}