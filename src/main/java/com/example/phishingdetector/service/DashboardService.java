package com.example.phishingdetector.service;

import com.example.phishingdetector.entity.PredictionResult;
import com.example.phishingdetector.repository.PredictionHistoryRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final PredictionHistoryRepository historyRepository;

    public DashboardService(PredictionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public DashboardStats getStats() {
        long totalScans = historyRepository.count();
        long safeCount = historyRepository.countByPrediction(PredictionResult.SAFE);
        long phishingCount = historyRepository.countByPrediction(PredictionResult.PHISHING);

        double phishingPercentage = calculatePhishingPercentage(totalScans, phishingCount);

        return new DashboardStats(totalScans, safeCount, phishingCount, phishingPercentage);
    }

    private double calculatePhishingPercentage(long totalScans, long phishingCount) {
        if (totalScans == 0) {
            return 0.0;
        }
        return (phishingCount * 100.0) / totalScans;
    }

    public static class DashboardStats {
        private final long totalScans;
        private final long safeCount;
        private final long phishingCount;
        private final double phishingPercentage;

        public DashboardStats(long totalScans, long safeCount, long phishingCount, double phishingPercentage) {
            this.totalScans = totalScans;
            this.safeCount = safeCount;
            this.phishingCount = phishingCount;
            this.phishingPercentage = phishingPercentage;
        }

        public long getTotalScans() { return totalScans; }
        public long getSafeCount() { return safeCount; }
        public long getPhishingCount() { return phishingCount; }
        public double getPhishingPercentage() { return phishingPercentage; }
    }
}