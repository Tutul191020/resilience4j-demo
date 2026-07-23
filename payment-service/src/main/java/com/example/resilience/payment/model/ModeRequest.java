package com.example.resilience.payment.model;

public record ModeRequest(ServiceMode mode, Long delayMs) {

    public ModeRequest {
        if (delayMs == null) {
            delayMs = 4000L;
        }
    }
}
