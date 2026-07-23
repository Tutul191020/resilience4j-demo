package com.example.resilience.payment.model;

public record PaymentRequest(String orderId, double amount) {
}
