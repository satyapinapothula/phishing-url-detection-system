package com.example.phishingdetector.ml;

import com.example.phishingdetector.feature.UrlFeatures;
import org.tribuo.Example;
import org.tribuo.classification.Label;
import org.tribuo.impl.ArrayExample;

import org.springframework.stereotype.Component;

@Component
public class UrlExampleConverter {
    public Example<Label> toExample(UrlFeatures features, String label) {
        String[] names = {
                "urlLength", "domainLength", "pathLength", "dotCount", "hyphenCount",
                "digitCount", "specialCharCount", "subdomainCount", "httpsPresent",
                "ipAddressUsed", "atSymbolPresent", "suspiciousKeywordCount",
                "urlShortenerUsed", "queryParamCount", "suspiciousDomainPattern"
        };

        double[] values = {
                features.getUrlLength(),
                features.getDomainLength(),
                features.getPathLength(),
                features.getDotCount(),
                features.getHyphenCount(),
                features.getDigitCount(),
                features.getSpecialCharCount(),
                features.getSubdomainCount(),
                boolToDouble(features.isHttpsPresent()),
                boolToDouble(features.isIpAddressUsed()),
                boolToDouble(features.isAtSymbolPresent()),
                features.getSuspiciousKeywordCount(),
                boolToDouble(features.isUrlShortenerUsed()),
                features.getQueryParamCount(),
                boolToDouble(features.isSuspiciousDomainPattern())
        };

        return new ArrayExample<>(new Label(label), names, values);
    }

    public Example<Label> toPredictionExample(UrlFeatures features) {
        return toExample(features, Label.UNKNOWN);
    }

    private double boolToDouble(boolean value) {
        return value ? 1.0 : 0.0;
    }
}