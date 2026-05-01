package com.monitoring.health.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public record MetricIngestRequest(
        @NotBlank String serverId,
        @NotNull Instant timestamp,
        double cpuUsagePercent,
        double memoryUsagePercent,
        double diskUsagePercent,
        @NotEmpty List<ProcessMetricDto> topProcesses
) {
}
