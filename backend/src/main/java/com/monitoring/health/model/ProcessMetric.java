package com.monitoring.health.model;

public record ProcessMetric(
        int pid,
        String name,
        double cpuPercent,
        long memoryBytes
) {
}
