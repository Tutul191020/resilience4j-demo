package com.example.resilience.order.controller;

import com.example.resilience.order.service.ImageProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageProcessingService imageProcessingService;

    @PostMapping("/process")
    public CompletableFuture<byte[]> processImage(@RequestBody byte[] input) {
        return imageProcessingService.processImage(input);
    }
}
