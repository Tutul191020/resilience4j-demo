package com.example.resilience.order.controller;

import com.example.resilience.order.model.Product;
import com.example.resilience.order.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/{userId}")
    public List<Product> getRecommendations(@PathVariable Long userId) {
        return recommendationService.getRecommendations(userId);
    }

    @PostMapping("/demo/fail")
    public Map<String, String> enableFailure(@RequestParam(defaultValue = "true") boolean enabled) {
        recommendationService.setSimulateFailure(enabled);
        return Map.of("simulateFailure", String.valueOf(enabled));
    }
}
