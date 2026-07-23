package com.example.resilience.order.service;

import com.example.resilience.order.model.Report;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ReportService {

    private final Map<Long, Report> cache = new ConcurrentHashMap<>();

    @TimeLimiter(name = "reportService", fallbackMethod = "reportFallback")
    public CompletableFuture<Report> generateReport(Long id) {
        return CompletableFuture.supplyAsync(() -> buildReport(id));
    }

    private Report buildReport(Long id) {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Report report = new Report(id, "Report content for id " + id, false);
        cache.put(id, report);
        return report;
    }

    @SuppressWarnings("unused")
    public CompletableFuture<Report> reportFallback(Long id, Throwable t) {
        log.warn("Report fallback for id {}: {}", id, t.getMessage());
        Report cached = cache.get(id);
        if (cached != null) {
            return CompletableFuture.completedFuture(new Report(id, cached.content(), true));
        }
        return CompletableFuture.completedFuture(Report.unavailable(id));
    }
}
