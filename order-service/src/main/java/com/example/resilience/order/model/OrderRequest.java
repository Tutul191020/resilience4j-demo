package com.example.resilience.order.model;

public record OrderRequest(String orderId, double amount) {
}
