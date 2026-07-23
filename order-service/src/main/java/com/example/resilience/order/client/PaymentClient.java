package com.example.resilience.order.client;

import com.example.resilience.order.model.PaymentRequest;
import com.example.resilience.order.model.PaymentResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class PaymentClient {

    private final RestClient paymentRestClient;

    @CircuitBreaker(name = "paymentService", fallbackMethod = "fallback")
    @Retry(name = "paymentService", fallbackMethod = "fallback")
    public PaymentResponse charge(PaymentRequest request) {
        return paymentRestClient.post()
                .uri("/api/payments")
                .body(request)
                .retrieve()
                .body(PaymentResponse.class);
    }

    @SuppressWarnings("unused")
    public PaymentResponse fallback(PaymentRequest request, Throwable t) {
        return PaymentResponse.pendingReview(request.orderId());
    }
}
