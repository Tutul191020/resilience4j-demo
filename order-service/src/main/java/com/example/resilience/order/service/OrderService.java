package com.example.resilience.order.service;

import com.example.resilience.order.model.OrderRequest;
import com.example.resilience.order.model.OrderResponse;
import com.example.resilience.order.model.PaymentRequest;
import com.example.resilience.order.model.PaymentResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final RestClient paymentRestClient;

    @CircuitBreaker(name = "paymentService", fallbackMethod = "paymentFallback")
    public OrderResponse placeOrder(OrderRequest request) {
        PaymentResponse paymentResponse = paymentRestClient.post()
                .uri("/api/payments")
                .body(new PaymentRequest(request.orderId(), request.amount()))
                .retrieve()
                .body(PaymentResponse.class);

        return new OrderResponse(
                request.orderId(),
                paymentResponse != null ? paymentResponse.status() : "UNKNOWN"
        );
    }

    @SuppressWarnings("unused")
    private OrderResponse paymentFallback(OrderRequest request, Exception ex) {
        return new OrderResponse(
                request.orderId(),
                "PAYMENT_SERVICE_UNAVAILABLE",
                true
        );
    }
}
