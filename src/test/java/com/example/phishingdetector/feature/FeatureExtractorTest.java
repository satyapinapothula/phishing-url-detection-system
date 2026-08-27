package com.example.phishingdetector.feature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureExtractorTest {

    private final FeatureExtractor extractor = new FeatureExtractor();

    @Test
    void extractsBasicLengthFeaturesForSimpleUrl() {
        UrlFeatures f = extractor.extract("https://www.wikipedia.org");

        assertEquals(25, f.getUrlLength());
        assertEquals(17, f.getDomainLength());
        assertEquals(0, f.getPathLength());
        assertEquals(2, f.getDotCount());
        assertTrue(f.isHttpsPresent());
    }

    @Test
    void detectsHttpsAbsent() {
        UrlFeatures f = extractor.extract("http://example.com");
        assertFalse(f.isHttpsPresent());
    }

    @Test
    void detectsIpAddressUsedAsHost() {
        UrlFeatures f = extractor.extract("http://192.168.1.1/login");
        assertTrue(f.isIpAddressUsed());
    }

    @Test
    void doesNotFlagRegularDomainAsIpAddress() {
        UrlFeatures f = extractor.extract("https://example.com");
        assertFalse(f.isIpAddressUsed());
    }

    @Test
    void detectsAtSymbolPresent() {
        UrlFeatures f = extractor.extract("http://real.com@evil.com");
        assertTrue(f.isAtSymbolPresent());
    }

    @Test
    void countsSuspiciousKeywords() {
        UrlFeatures f = extractor.extract("http://secure-login-verify-account.com");
        // "secure", "login", "verify", "account" - 4 known keywords
        assertEquals(4, f.getSuspiciousKeywordCount());
    }

    @Test
    void detectsUrlShortener() {
        UrlFeatures f = extractor.extract("https://bit.ly/abc123");
        assertTrue(f.isUrlShortenerUsed());
    }

    @Test
    void doesNotFlagNonShortenerDomain() {
        UrlFeatures f = extractor.extract("https://example.com");
        assertFalse(f.isUrlShortenerUsed());
    }

    @Test
    void countsQueryParameters() {
        UrlFeatures f = extractor.extract("https://example.com/search?user=1&sess=2");
        assertEquals(2, f.getQueryParamCount());
    }

    @Test
    void returnsZeroQueryParamsWhenNoneProvided() {
        UrlFeatures f = extractor.extract("https://example.com/page");
        assertEquals(0, f.getQueryParamCount());
    }

    @Test
    void countsSubdomainsCorrectly() {
        // host has 7 labels total -> 7 - 2 = 5 subdomains
        UrlFeatures f = extractor.extract(
                "http://secure-login-verify-account.192.168.1.1.phish-example.com/login?user=1&sess=2");
        assertEquals(5, f.getSubdomainCount());
    }

    @Test
    void detectsSuspiciousDomainPatternWithManyHyphens() {
        UrlFeatures f = extractor.extract("http://192.168.1.1-secure-login-verify.com/account");
        assertTrue(f.isSuspiciousDomainPattern());
    }

    @Test
    void doesNotFlagOrdinaryDomainAsSuspiciousPattern() {
        UrlFeatures f = extractor.extract("https://debitcard.com.au/");
        assertFalse(f.isSuspiciousDomainPattern());
    }

    @Test
    void countsHyphensAndDigitsInFullUrl() {
        UrlFeatures f = extractor.extract("http://192.168.1.1-secure-login-verify.com/account");
        assertEquals(3, f.getHyphenCount());
        assertEquals(8, f.getDigitCount());
    }
}