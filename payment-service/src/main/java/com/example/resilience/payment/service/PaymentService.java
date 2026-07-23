package com.example.resilience.payment.service;

import com.example.resilience.payment.model.PaymentRequest;
import com.example.resilience.payment.model.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final ServiceBehavior serviceBehavior;
    private final IdempotencyStore idempotencyStore;

    public PaymentResponse processPayment(PaymentRequest request, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            PaymentResponse cached = idempotencyStore.find(idempotencyKey);
            if (cached != null) {
                return new PaymentResponse(cached.orderId(), cached.status(), true);
            }
        }

        try {
            serviceBehavior.applyBehavior();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceUnavailableException("Payment processing interrupted");
        }

        PaymentResponse response = PaymentResponse.success(request.orderId());
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            idempotencyStore.save(idempotencyKey, response);
        }
        return response;
    }
}
