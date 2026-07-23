package com.example.resilience.payment.service;

import com.example.resilience.payment.model.PaymentResponse;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class IdempotencyStore {

    private final Map<String, PaymentResponse> store = new ConcurrentHashMap<>();

    public PaymentResponse find(String idempotencyKey) {
        return store.get(idempotencyKey);
    }

    public void save(String idempotencyKey, PaymentResponse response) {
        store.put(idempotencyKey, response);
    }

    public void clear() {
        store.clear();
    }
}
