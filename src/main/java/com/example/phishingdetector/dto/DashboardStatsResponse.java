package com.example.phishingdetector.dto;

import com.example.phishingdetector.service.DashboardService;

public class DashboardStatsResponse {

    private final long totalScans;
    private final long safeCount;
    private final long phishingCount;
    private final double phishingPercentage;

    public DashboardStatsResponse(DashboardService.DashboardStats stats) {
        this.totalScans = stats.getTotalScans();
        this.safeCount = stats.getSafeCount();
        this.phishingCount = stats.getPhishingCount();
        this.phishingPercentage = stats.getPhishingPercentage();
    }

    public long getTotalScans() { return totalScans; }
    public long getSafeCount() { return safeCount; }
    public long getPhishingCount() { return phishingCount; }
    public double getPhishingPercentage() { return phishingPercentage; }
}