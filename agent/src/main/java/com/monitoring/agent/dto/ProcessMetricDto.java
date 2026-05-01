package com.monitoring.agent.dto;

public record ProcessMetricDto(
        int pid,
        String name,
        double cpuPercent,
        long memoryBytes
) {
}
