package com.monitoring.health.dto;

import java.time.Instant;
import java.util.List;

public record MetricResponse(
        String id,
        String serverId,
        Instant timestamp,
        double cpuUsagePercent,
        double memoryUsagePercent,
        double diskUsagePercent,
        List<ProcessMetricDto> topProcesses
) {
}
