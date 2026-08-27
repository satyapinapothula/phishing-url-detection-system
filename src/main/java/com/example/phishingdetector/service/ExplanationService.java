package com.example.phishingdetector.service;

import com.example.phishingdetector.feature.UrlFeatures;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Produces human-readable explanation bullet points from extracted URL
 * features. Kept separate from MLPredictionService: this class only
 * describes patterns found in the features, it never runs model inference
 * and never influences the prediction itself.
 *
 * Rules and thresholds moved unchanged from the Phase 13 client-side
 * placeholder (scanner.js renderExplanation) - this is now the single
 * source of truth for explanation text.
 */
@Service
public class ExplanationService {

    public List<String> explain(UrlFeatures features) {
        List<String> points = new ArrayList<>();

        if (!features.isHttpsPresent()) {
            points.add("URL does not use HTTPS.");
        }
        if (features.isIpAddressUsed()) {
            points.add("URL uses a raw IP address instead of a domain name.");
        }
        if (features.isAtSymbolPresent()) {
            points.add("URL contains an \"@\" symbol, which can be used to obscure the real destination.");
        }
        if (features.getSuspiciousKeywordCount() > 0) {
            points.add("URL contains " + features.getSuspiciousKeywordCount()
                    + " suspicious keyword(s) (e.g. \"login\", \"verify\").");
        }
        if (features.isUrlShortenerUsed()) {
            points.add("URL uses a known URL-shortening service.");
        }
        if (features.isSuspiciousDomainPattern()) {
            points.add("Domain has an unusual pattern (excessive hyphens or digits).");
        }
        if (features.getSubdomainCount() >= 3) {
            points.add("URL has " + features.getSubdomainCount() + " subdomains, more than typical.");
        }

        if (points.isEmpty()) {
            points.add("No strongly suspicious indicators were found in this URL's structure.");
        }

        return points;
    }
}