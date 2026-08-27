package com.example.phishingdetector.feature;

public class UrlFeatures {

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

    public UrlFeatures(int urlLength, int domainLength, int pathLength, int dotCount,
                        int hyphenCount, int digitCount, int specialCharCount, int subdomainCount,
                        boolean httpsPresent, boolean ipAddressUsed, boolean atSymbolPresent,
                        int suspiciousKeywordCount, boolean urlShortenerUsed, int queryParamCount,
                        boolean suspiciousDomainPattern) {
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