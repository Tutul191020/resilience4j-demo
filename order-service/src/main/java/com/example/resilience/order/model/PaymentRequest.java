package com.example.resilience.order.model;

public record PaymentRequest(String orderId, double amount) {
}
