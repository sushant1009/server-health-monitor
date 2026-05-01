package com.monitoring.health.utils;

import com.monitoring.health.dto.MetricIngestRequest;
import com.monitoring.health.dto.MetricResponse;
import com.monitoring.health.dto.ProcessMetricDto;
import com.monitoring.health.model.ProcessMetric;
import com.monitoring.health.model.ServerMetric;

import java.util.List;

public final class MetricMapper {

    private MetricMapper() {
    }

    public static ServerMetric toEntity(MetricIngestRequest request) {
        ServerMetric metric = new ServerMetric();
        metric.setServerId(request.serverId());
        metric.setTimestamp(request.timestamp());
        metric.setCpuUsagePercent(request.cpuUsagePercent());
        metric.setMemoryUsagePercent(request.memoryUsagePercent());
        metric.setDiskUsagePercent(request.diskUsagePercent());
        metric.setTopProcesses(request.topProcesses().stream()
                .map(process -> new ProcessMetric(process.pid(), process.name(), process.cpuPercent(), process.memoryBytes()))
                .toList());
        return metric;
    }

    public static MetricResponse toResponse(ServerMetric metric) {
        List<ProcessMetricDto> processList = metric.getTopProcesses() == null ? List.of() : metric.getTopProcesses().stream()
                .map(process -> new ProcessMetricDto(process.pid(), process.name(), process.cpuPercent(), process.memoryBytes()))
                .toList();

        return new MetricResponse(
                metric.getId(),
                metric.getServerId(),
                metric.getTimestamp(),
                metric.getCpuUsagePercent(),
                metric.getMemoryUsagePercent(),
                metric.getDiskUsagePercent(),
                processList
        );
    }
}
