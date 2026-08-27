package com.example.phishingdetector.service;

import com.example.phishingdetector.feature.UrlFeatures;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplanationServiceTest {

    private final ExplanationService explanationService = new ExplanationService();

    private UrlFeatures cleanFeatures() {
        return new UrlFeatures(
                25, 16, 1, 2, 0, 0, 0, 1,
                true, false, false, 0, false, 0, false
        );
    }

    @Test
    void returnsFallbackMessageWhenNoIndicatorsPresent() {
        List<String> explanation = explanationService.explain(cleanFeatures());

        assertEquals(1, explanation.size());
        assertTrue(explanation.get(0).contains("No strongly suspicious indicators"));
    }

    @Test
    void flagsMissingHttps() {
        UrlFeatures f = new UrlFeatures(
                25, 16, 1, 2, 0, 0, 0, 1,
                false, false, false, 0, false, 0, false
        );

        List<String> explanation = explanationService.explain(f);
        assertTrue(explanation.stream().anyMatch(p -> p.contains("does not use HTTPS")));
    }

    @Test
    void flagsIpAddressUsage() {
        UrlFeatures f = new UrlFeatures(
                20, 11, 0, 3, 0, 4, 0, 0,
                true, true, false, 0, false, 0, false
        );

        List<String> explanation = explanationService.explain(f);
        assertTrue(explanation.stream().anyMatch(p -> p.contains("raw IP address")));
    }

    @Test
    void flagsAtSymbolPresent() {
        UrlFeatures f = new UrlFeatures(
                25, 16, 1, 2, 0, 0, 0, 1,
                true, false, true, 0, false, 0, false
        );

        List<String> explanation = explanationService.explain(f);
        assertTrue(explanation.stream().anyMatch(p -> p.contains("@")));
    }

    @Test
    void flagsSuspiciousKeywordCountWithActualNumber() {
        UrlFeatures f = new UrlFeatures(
                40, 30, 8, 4, 3, 8, 0, 3,
                false, false, false, 4, false, 0, true
        );

        List<String> explanation = explanationService.explain(f);
        assertTrue(explanation.stream().anyMatch(p -> p.contains("4 suspicious keyword")));
    }

    @Test
    void flagsUrlShortenerUsage() {
        UrlFeatures f = new UrlFeatures(
                22, 9, 6, 1, 0, 0, 0, 0,
                true, false, false, 0, true, 0, false
        );

        List<String> explanation = explanationService.explain(f);
        assertTrue(explanation.stream().anyMatch(p -> p.contains("URL-shortening service")));
    }

    @Test
    void flagsExcessiveSubdomainCount() {
        UrlFeatures f = new UrlFeatures(
                50, 35, 8, 4, 3, 8, 0, 3,
                false, false, false, 4, false, 0, true
        );

        List<String> explanation = explanationService.explain(f);
        assertTrue(explanation.stream().anyMatch(p -> p.contains("3 subdomains")));
    }

    @Test
    void doesNotFlagSubdomainCountBelowThreshold() {
        UrlFeatures f = new UrlFeatures(
                25, 16, 1, 2, 0, 0, 0, 2,
                true, false, false, 0, false, 0, false
        );

        List<String> explanation = explanationService.explain(f);
        assertTrue(explanation.stream().noneMatch(p -> p.contains("subdomains")));
    }
}