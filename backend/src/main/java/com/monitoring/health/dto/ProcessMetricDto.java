package com.monitoring.health.dto;

public record ProcessMetricDto(
        int pid,
        String name,
        double cpuPercent,
        long memoryBytes
) {
}
