package com.example.resilience.payment.service;

import com.example.resilience.payment.model.ServiceMode;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ServiceBehavior {

    private final AtomicReference<ServiceMode> mode = new AtomicReference<>(ServiceMode.HEALTHY);
    private final AtomicLong delayMs = new AtomicLong(4000);
    private final AtomicLong userCallCount = new AtomicLong(0);

    public ServiceMode getMode() {
        return mode.get();
    }

    public long getDelayMs() {
        return delayMs.get();
    }

    public void setMode(ServiceMode newMode, long newDelayMs) {
        mode.set(newMode);
        delayMs.set(newDelayMs);
        userCallCount.set(0);
    }

    public void applyBehavior() throws InterruptedException {
        ServiceMode currentMode = mode.get();
        switch (currentMode) {
            case HEALTHY -> Thread.sleep(100);
            case SLOW -> Thread.sleep(delayMs.get());
            case FAIL -> throw new ServiceUnavailableException("Payment service is unavailable (demo FAIL mode)");
            default -> Thread.sleep(100);
        }
    }

    public boolean shouldFailUserCall() {
        long count = userCallCount.incrementAndGet();
        return count <= 2;
    }

    public void resetUserCallCount() {
        userCallCount.set(0);
    }
}
