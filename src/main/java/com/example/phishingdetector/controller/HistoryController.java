package com.example.phishingdetector.controller;

import com.example.phishingdetector.dto.PredictionHistoryResponse;
import com.example.phishingdetector.entity.PredictionHistory;
import com.example.phishingdetector.repository.PredictionHistoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class HistoryController {

    private final PredictionHistoryRepository historyRepository;

    public HistoryController(PredictionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @GetMapping("/api/history")
    public List<PredictionHistoryResponse> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<PredictionHistory> historyPage = historyRepository.findAllByOrderByScannedAtDesc(pageable);

        return historyPage.getContent()
                .stream()
                .map(PredictionHistoryResponse::new)
                .toList();
    }
}