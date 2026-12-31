package dev.repointel.api.controller;

import dev.repointel.api.dto.AnalysisReportResponse;
import dev.repointel.api.dto.AnalysisRequest;
import dev.repointel.api.dto.AnalysisResponse;
import dev.repointel.api.service.AnalysisService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analyses")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping
    public ResponseEntity<AnalysisResponse> analyzeRepository(
            @Valid @RequestBody AnalysisRequest request
    ) {

        AnalysisResponse response =
                analysisService.analyze(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{analysisId}/report")
    public ResponseEntity<AnalysisReportResponse> getReport(
            @PathVariable UUID analysisId
    ) {

        AnalysisReportResponse report =
                analysisService.getReport(analysisId);

        return ResponseEntity.ok(report);
    }
}

