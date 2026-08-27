package com.example.phishingdetector.dto;

import com.example.phishingdetector.entity.PredictionHistory;

import java.time.LocalDateTime;

public class PredictionHistoryResponse {

    private final Long id;
    private final String url;
    private final String prediction;
    private final double confidence;
    private final LocalDateTime scannedAt;

    private final int urlLength;
    private final int domainLength;
    private final int pathLength;
    private final int dotCount;
    private final int hyphenCount;
    private final int digitCount;
    private final int specialCharCount;
    private final int subdomainCount;
    private final boolean httpsPresent;
    private final boolean ipAddressUsed;
    private final boolean atSymbolPresent;
    private final int suspiciousKeywordCount;
    private final boolean urlShortenerUsed;
    private final int queryParamCount;
    private final boolean suspiciousDomainPattern;

    public PredictionHistoryResponse(PredictionHistory entity) {
        this.id = entity.getId();
        this.url = entity.getUrl();
        this.prediction = entity.getPrediction().name();
        this.confidence = entity.getConfidence();
        this.scannedAt = entity.getScannedAt();
        this.urlLength = entity.getUrlLength();
        this.domainLength = entity.getDomainLength();
        this.pathLength = entity.getPathLength();
        this.dotCount = entity.getDotCount();
        this.hyphenCount = entity.getHyphenCount();
        this.digitCount = entity.getDigitCount();
        this.specialCharCount = entity.getSpecialCharCount();
        this.subdomainCount = entity.getSubdomainCount();
        this.httpsPresent = entity.isHttpsPresent();
        this.ipAddressUsed = entity.isIpAddressUsed();
        this.atSymbolPresent = entity.isAtSymbolPresent();
        this.suspiciousKeywordCount = entity.getSuspiciousKeywordCount();
        this.urlShortenerUsed = entity.isUrlShortenerUsed();
        this.queryParamCount = entity.getQueryParamCount();
        this.suspiciousDomainPattern = entity.isSuspiciousDomainPattern();
    }

    public Long getId() { return id; }
    public String getUrl() { return url; }
    public String getPrediction() { return prediction; }
    public double getConfidence() { return confidence; }
    public LocalDateTime getScannedAt() { return scannedAt; }
    public int getUrlLength() { return urlLength; }
    public int getDomainLength() { return domainLength; }
    public int getPathLength() { return pathLength; }
    public int getDotCount() { return dotCount; }
    public int getHyphenCount() { return hyphenCount; }
    public int getDigitCount() { return digitCount; }
    public int getSpecialCharCount() { return specialCharCount; }
    public int getSubdomainCount() { return subdomainCount; }
    public boolean isHttpsPresent() { return httpsPresent; }
    public boolean isIpAddressUsed() { return ipAddressUsed; }
    public boolean isAtSymbolPresent() { return atSymbolPresent; }
    public int getSuspiciousKeywordCount() { return suspiciousKeywordCount; }
    public boolean isUrlShortenerUsed() { return urlShortenerUsed; }
    public int getQueryParamCount() { return queryParamCount; }
    public boolean isSuspiciousDomainPattern() { return suspiciousDomainPattern; }
}