package com.example.resilience.order.model;

public record OrderResponse(String orderId, String status, boolean fallback) {

    public OrderResponse(String orderId, String status) {
        this(orderId, status, false);
    }
}
