package com.example.resilience.order.model;

public record Report(Long id, String content, boolean stale) {

    public static Report unavailable(Long id) {
        return new Report(id, "Report unavailable", true);
    }
}
