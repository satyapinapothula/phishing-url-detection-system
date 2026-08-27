package com.example.phishingdetector.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.tribuo.Model;
import org.tribuo.classification.Label;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;

@Configuration
public class MlModelConfig {

    @Value("classpath:models/random_forest.model")
    private Resource modelResource;

    @Bean
    @SuppressWarnings("unchecked")
    public Model<Label> phishingDetectionModel() throws IOException, ClassNotFoundException {
        try (InputStream inputStream = modelResource.getInputStream();
             ObjectInputStream objectInputStream = new ObjectInputStream(inputStream)) {
            Model<Label> model = (Model<Label>) objectInputStream.readObject();
            System.out.println("Loaded ML model: " + model.getClass().getSimpleName()
                    + " with " + model.getFeatureIDMap().size() + " features");
            return model;
        }
    }
}