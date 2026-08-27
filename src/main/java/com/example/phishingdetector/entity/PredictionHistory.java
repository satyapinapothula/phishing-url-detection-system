package com.example.phishingdetector.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "prediction_history")
public class PredictionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 2048, nullable = false)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PredictionResult prediction;

    @Column(nullable = false)
    private double confidence;

    @Column(nullable = false)
    private LocalDateTime scannedAt;

    // 15 extracted features - names and types match FeatureExtractor/UrlFeatures exactly
    @Column(nullable = false)
    private int urlLength;

    @Column(nullable = false)
    private int domainLength;

    @Column(nullable = false)
    private int pathLength;

    @Column(nullable = false)
    private int dotCount;

    @Column(nullable = false)
    private int hyphenCount;

    @Column(nullable = false)
    private int digitCount;

    @Column(nullable = false)
    private int specialCharCount;

    @Column(nullable = false)
    private int subdomainCount;

    @Column(nullable = false)
    private boolean httpsPresent;

    @Column(nullable = false)
    private boolean ipAddressUsed;

    @Column(nullable = false)
    private boolean atSymbolPresent;

    @Column(nullable = false)
    private int suspiciousKeywordCount;

    @Column(nullable = false)
    private boolean urlShortenerUsed;

    @Column(nullable = false)
    private int queryParamCount;

    @Column(nullable = false)
    private boolean suspiciousDomainPattern;

    protected PredictionHistory() {
        // Required no-arg constructor for JPA/Hibernate
    }

    public PredictionHistory(String url, PredictionResult prediction, double confidence,
                              int urlLength, int domainLength, int pathLength, int dotCount,
                              int hyphenCount, int digitCount, int specialCharCount, int subdomainCount,
                              boolean httpsPresent, boolean ipAddressUsed, boolean atSymbolPresent,
                              int suspiciousKeywordCount, boolean urlShortenerUsed, int queryParamCount,
                              boolean suspiciousDomainPattern) {
        this.url = url;
        this.prediction = prediction;
        this.confidence = confidence;
        this.urlLength = urlLength;
        this.domainLength = domainLength;
        this.pathLength = pathLength;
        this.dotCount = dotCount;
        this.hyphenCount = hyphenCount;
        this.digitCount = digitCount;
        this.specialCharCount = specialCharCount;
        this.subdomainCount = subdomainCount;
        this.httpsPresent = httpsPresent;
        this.ipAddressUsed = ipAddressUsed;
        this.atSymbolPresent = atSymbolPresent;
        this.suspiciousKeywordCount = suspiciousKeywordCount;
        this.urlShortenerUsed = urlShortenerUsed;
        this.queryParamCount = queryParamCount;
        this.suspiciousDomainPattern = suspiciousDomainPattern;
    }

    @PrePersist
    protected void onCreate() {
        this.scannedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getUrl() { return url; }
    public PredictionResult getPrediction() { return prediction; }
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