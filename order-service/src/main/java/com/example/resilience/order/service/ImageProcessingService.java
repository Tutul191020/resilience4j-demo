package com.example.resilience.order.service;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class ImageProcessingService {

    @Bulkhead(name = "imageProcessing", type = Bulkhead.Type.THREADPOOL, fallbackMethod = "processFallback")
    public CompletableFuture<byte[]> processImage(byte[] input) {
        return CompletableFuture.supplyAsync(() -> resizeAndCompress(input));
    }

    private byte[] resizeAndCompress(byte[] input) {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Processed image of {} bytes", input.length);
        return ("processed:" + input.length).getBytes();
    }

    @SuppressWarnings("unused")
    public CompletableFuture<byte[]> processFallback(byte[] input, Throwable t) {
        return CompletableFuture.completedFuture("bulkhead-rejected".getBytes());
    }
}
