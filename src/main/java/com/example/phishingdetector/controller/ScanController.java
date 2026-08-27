package com.example.phishingdetector.controller;

import com.example.phishingdetector.dto.ScanRequest;
import com.example.phishingdetector.dto.ScanResponse;
import com.example.phishingdetector.exception.InvalidUrlException;
import com.example.phishingdetector.feature.UrlFeatures;
import com.example.phishingdetector.ml.PredictionResult;
import com.example.phishingdetector.service.PredictionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ScanController {

    private final PredictionService predictionService;

    public ScanController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/api/scan")
    public ScanResponse scan(@Valid @RequestBody ScanRequest request) {
        String url = request.getUrl();
        validateUrlFormat(url);

        PredictionService.ScanOutcome outcome = predictionService.scan(url);
        UrlFeatures features = outcome.getFeatures();
        PredictionResult result = outcome.getPredictionResult();
        List<String> explanation = outcome.getExplanation();

        return new ScanResponse(
                url,
                result.getLabel(),
                result.getConfidence(),
                featuresToMap(features),
                explanation
        );
    }

    private void validateUrlFormat(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new InvalidUrlException("URL must start with http:// or https://");
        }
        try {
            new URI(url);
        } catch (URISyntaxException e) {
            throw new InvalidUrlException("URL is not a valid URL format");
        }
    }

    private Map<String, Object> featuresToMap(UrlFeatures f) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("urlLength", f.getUrlLength());
        map.put("domainLength", f.getDomainLength());
        map.put("pathLength", f.getPathLength());
        map.put("dotCount", f.getDotCount());
        map.put("hyphenCount", f.getHyphenCount());
        map.put("digitCount", f.getDigitCount());
        map.put("specialCharCount", f.getSpecialCharCount());
        map.put("subdomainCount", f.getSubdomainCount());
        map.put("httpsPresent", f.isHttpsPresent());
        map.put("ipAddressUsed", f.isIpAddressUsed());
        map.put("atSymbolPresent", f.isAtSymbolPresent());
        map.put("suspiciousKeywordCount", f.getSuspiciousKeywordCount());
        map.put("urlShortenerUsed", f.isUrlShortenerUsed());
        map.put("queryParamCount", f.getQueryParamCount());
        map.put("suspiciousDomainPattern", f.isSuspiciousDomainPattern());
        return map;
    }
}