package com.example.resilience.payment.controller;

import com.example.resilience.payment.model.ModeRequest;
import com.example.resilience.payment.model.ModeStatus;
import com.example.resilience.payment.model.PaymentRequest;
import com.example.resilience.payment.model.PaymentResponse;
import com.example.resilience.payment.service.IdempotencyStore;
import com.example.resilience.payment.service.PaymentService;
import com.example.resilience.payment.service.ServiceBehavior;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ServiceBehavior serviceBehavior;
    private final IdempotencyStore idempotencyStore;

    @PostMapping("/mode")
    public ModeStatus setMode(@RequestBody ModeRequest request) {
        serviceBehavior.setMode(request.mode(), request.delayMs());
        idempotencyStore.clear();
        return new ModeStatus(serviceBehavior.getMode(), serviceBehavior.getDelayMs());
    }

    @GetMapping("/mode")
    public ModeStatus getMode() {
        return new ModeStatus(serviceBehavior.getMode(), serviceBehavior.getDelayMs());
    }
}
