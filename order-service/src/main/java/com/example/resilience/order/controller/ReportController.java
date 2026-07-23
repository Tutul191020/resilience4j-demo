package com.example.resilience.order.controller;

import com.example.resilience.order.model.Report;
import com.example.resilience.order.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/{id}")
    public CompletableFuture<Report> generateReport(@PathVariable Long id) {
        return reportService.generateReport(id);
    }
}
