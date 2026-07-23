package com.example.resilience.order.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class Resilience4jEventConfig {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @PostConstruct
    void registerEventListeners() {
        circuitBreakerRegistry.getEventPublisher()
                .onEntryAdded(event -> registerEventListeners(event.getAddedEntry()));

        circuitBreakerRegistry.getAllCircuitBreakers()
                .forEach(this::registerEventListeners);
    }

    private void registerEventListeners(CircuitBreaker circuitBreaker) {
        circuitBreaker.getEventPublisher()
                .onStateTransition(event -> log.warn(
                        "CircuitBreaker '{}' transitioned from {} to {}",
                        circuitBreaker.getName(),
                        event.getStateTransition().getFromState(),
                        event.getStateTransition().getToState()))
                .onFailureRateExceeded(event -> log.warn(
                        "CircuitBreaker '{}' failure rate exceeded: {}%",
                        circuitBreaker.getName(),
                        event.getFailureRate()))
                .onSlowCallRateExceeded(event -> log.warn(
                        "CircuitBreaker '{}' slow call rate exceeded: {}%",
                        circuitBreaker.getName(),
                        event.getSlowCallRate()))
                .onError(event -> log.debug(
                        "CircuitBreaker '{}' recorded error: {}",
                        circuitBreaker.getName(),
                        event.getThrowable().getMessage()));
    }
}
