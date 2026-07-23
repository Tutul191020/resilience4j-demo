package com.example.resilience.order.controller;

import com.example.resilience.order.client.PaymentClient;
import com.example.resilience.order.model.PaymentRequest;
import com.example.resilience.order.model.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/charges")
@RequiredArgsConstructor
public class ChargeController {

    private final PaymentClient paymentClient;

    @PostMapping
    public PaymentResponse charge(@RequestBody PaymentRequest request) {
        return paymentClient.charge(request);
    }
}
