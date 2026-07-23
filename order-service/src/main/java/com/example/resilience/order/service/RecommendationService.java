package com.example.resilience.order.service;

import com.example.resilience.order.model.Product;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
public class RecommendationService {

    private final Map<Long, List<Product>> cache = new ConcurrentHashMap<>();
    private final AtomicBoolean simulateFailure = new AtomicBoolean(false);

    public void setSimulateFailure(boolean value) {
        simulateFailure.set(value);
    }

    @CircuitBreaker(name = "recommendationService", fallbackMethod = "fallbackRecommendations")
    public List<Product> getRecommendations(Long userId) {
        if (simulateFailure.get()) {
            throw new RuntimeException("Recommendation service unavailable (demo)");
        }

        List<Product> recommendations = List.of(
                new Product(1L, "Wireless Headphones"),
                new Product(2L, "Smart Watch"),
                new Product(3L, "USB-C Hub")
        );
        cache.put(userId, recommendations);
        return recommendations;
    }

    @SuppressWarnings("unused")
    public List<Product> fallbackRecommendations(Long userId, Throwable t) {
        log.warn("Falling back for user {}: {}", userId, t.getMessage());
        List<Product> cached = cache.get(userId);
        if (cached != null) {
            return cached.stream()
                    .map(p -> new Product(p.id(), p.name() + " (stale)"))
                    .toList();
        }
        return getTopSellers();
    }

    private List<Product> getTopSellers() {
        return List.of(
                new Product(101L, "Best Seller: Coffee Maker"),
                new Product(102L, "Best Seller: Desk Lamp"),
                new Product(103L, "Best Seller: Notebook Set")
        );
    }
}
