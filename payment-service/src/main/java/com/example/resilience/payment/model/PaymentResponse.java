package com.example.resilience.payment.model;

public record PaymentResponse(String orderId, String status, boolean fromCache) {

    public static PaymentResponse success(String orderId) {
        return new PaymentResponse(orderId, "PAID", false);
    }
}
