package com.example.resilience.order.service;

import com.example.resilience.order.model.SearchResult;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    @RateLimiter(name = "searchApi", fallbackMethod = "rateLimitFallback")
    public SearchResult search(String query) {
        return new SearchResult(query, "Results for: " + query);
    }

    @SuppressWarnings("unused")
    public SearchResult rateLimitFallback(String query, Throwable t) {
        return new SearchResult(query, "RATE_LIMITED - try again later");
    }
}
