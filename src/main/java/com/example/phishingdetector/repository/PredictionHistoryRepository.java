package com.example.phishingdetector.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.phishingdetector.entity.PredictionHistory;
import com.example.phishingdetector.entity.PredictionResult;

@Repository
public interface PredictionHistoryRepository extends JpaRepository<PredictionHistory, Long> {

    Page<PredictionHistory> findAllByOrderByScannedAtDesc(Pageable pageable);

    long countByPrediction(PredictionResult prediction);
}