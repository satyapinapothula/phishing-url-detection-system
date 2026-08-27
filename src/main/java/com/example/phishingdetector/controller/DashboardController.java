package com.example.phishingdetector.controller;

import com.example.phishingdetector.dto.DashboardStatsResponse;
import com.example.phishingdetector.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/dashboard/stats")
    public DashboardStatsResponse getStats() {
        DashboardService.DashboardStats stats = dashboardService.getStats();
        return new DashboardStatsResponse(stats);
    }
}