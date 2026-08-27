package com.example.phishingdetector.feature;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.regex.Pattern;


import org.springframework.stereotype.Component;

@Component
public class FeatureExtractor {
    // ... rest of the class unchanged
    // Common patterns attackers use in phishing URLs (login pages, account
    // verification prompts, urgency-based wording).
    private static final List<String> SUSPICIOUS_KEYWORDS = List.of(
            "login", "signin", "verify", "account", "update", "secure",
            "banking", "confirm", "password", "webscr", "ebayisapi"
    );

    // Well-known URL shortening services. A shortened URL hides the real
    // destination, which is a common phishing evasion technique.
    private static final List<String> URL_SHORTENERS = List.of(
            "bit.ly", "tinyurl.com", "goo.gl", "t.co", "ow.ly", "is.gd", "buff.ly"
    );

    // Matches a raw IPv4 address used as the host, e.g. http://192.168.1.1/login
    private static final Pattern IPV4_PATTERN =
            Pattern.compile("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$");

    public UrlFeatures extract(String rawUrl) {
        URI uri = parse(rawUrl);

        String host = uri.getHost() != null ? uri.getHost() : "";
        String path = uri.getPath() != null ? uri.getPath() : "";
        String query = uri.getQuery() != null ? uri.getQuery() : "";

        return new UrlFeatures(
                rawUrl.length(),
                host.length(),
                path.length(),
                countChar(rawUrl, '.'),
                countChar(rawUrl, '-'),
                countDigits(rawUrl),
                countSpecialChars(rawUrl),
                countSubdomains(host),
                rawUrl.toLowerCase().startsWith("https://"),
                isIpAddress(host),
                rawUrl.contains("@"),
                countSuspiciousKeywords(rawUrl),
                isUrlShortener(host),
                countQueryParams(query),
                hasSuspiciousDomainPattern(host)
        );
    }

    private URI parse(String rawUrl) {
        try {
            return new URI(rawUrl);
        } catch (URISyntaxException e) {
            // Should not normally happen - ScanController validates format first.
            throw new IllegalArgumentException("Cannot parse URL for feature extraction: " + rawUrl);
        }
    }

    private int countChar(String text, char target) {
        int count = 0;
        for (char c : text.toCharArray()) {
            if (c == target) count++;
        }
        return count;
    }

    private int countDigits(String text) {
        int count = 0;
        for (char c : text.toCharArray()) {
            if (Character.isDigit(c)) count++;
        }
        return count;
    }

    private int countSpecialChars(String text) {
        // Special = not a letter, digit, or one of the "normal" URL characters.
        int count = 0;
        for (char c : text.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && ":/._-?=&%".indexOf(c) == -1) {
                count++;
            }
        }
        return count;
    }

    private int countSubdomains(String host) {
        if (host.isEmpty()) return 0;
        // e.g. "mail.accounts.example.com" -> 4 labels -> 2 subdomains
        // beyond "example.com" (domain + TLD).
        String[] labels = host.split("\\.");
        return Math.max(0, labels.length - 2);
    }

    private boolean isIpAddress(String host) {
        return IPV4_PATTERN.matcher(host).matches();
    }

    private int countSuspiciousKeywords(String rawUrl) {
        String lower = rawUrl.toLowerCase();
        int count = 0;
        for (String keyword : SUSPICIOUS_KEYWORDS) {
            if (lower.contains(keyword)) count++;
        }
        return count;
    }

    private boolean isUrlShortener(String host) {
        String lowerHost = host.toLowerCase();
        return URL_SHORTENERS.stream().anyMatch(lowerHost::contains);
    }

    private int countQueryParams(String query) {
        if (query.isEmpty()) return 0;
        return query.split("&").length;
    }

    private boolean hasSuspiciousDomainPattern(String host) {
        // Flags domains with excessive hyphens (common in typosquatting,
        // e.g. "secure-paypal-login-verify.com") or excessive digit runs
        // (e.g. "192-168-1-1.phish.com" style obfuscation).
        long hyphenCount = host.chars().filter(c -> c == '-').count();
        long digitCount = host.chars().filter(Character::isDigit).count();
        return hyphenCount >= 3 || digitCount >= 5;
    }
}