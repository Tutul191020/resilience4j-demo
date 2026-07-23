package com.example.resilience.order.model;

public record PaymentResponse(String orderId, String status) {

    public static PaymentResponse pendingReview(String orderId) {
        return new PaymentResponse(orderId, "PENDING_REVIEW");
    }
}
