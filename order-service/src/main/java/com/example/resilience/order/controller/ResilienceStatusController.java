package com.example.resilience.order.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resilience")
@RequiredArgsConstructor
public class ResilienceStatusController {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> result = new LinkedHashMap<>();
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb -> {
            CircuitBreaker.Metrics metrics = cb.getMetrics();
            result.put(cb.getName(), Map.of(
                    "state", cb.getState().name(),
                    "failureRate", metrics.getFailureRate(),
                    "slowCallRate", metrics.getSlowCallRate(),
                    "bufferedCalls", metrics.getNumberOfBufferedCalls(),
                    "failedCalls", metrics.getNumberOfFailedCalls(),
                    "slowCalls", metrics.getNumberOfSlowCalls(),
                    "successfulCalls", metrics.getNumberOfSuccessfulCalls()
            ));
        });
        return result;
    }
}
