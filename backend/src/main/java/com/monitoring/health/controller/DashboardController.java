package com.monitoring.health.controller;

import com.monitoring.health.dto.AlertDto;
import com.monitoring.health.dto.MetricResponse;
import com.monitoring.health.service.AlertService;
import com.monitoring.health.service.MetricService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final MetricService metricService;
    private final AlertService alertService;

    public DashboardController(MetricService metricService, AlertService alertService) {
        this.metricService = metricService;
        this.alertService = alertService;
    }

    @GetMapping("/metrics/latest/{serverId}")
    public MetricResponse getLatest(@PathVariable String serverId) {
        return metricService.getLatestMetric(serverId);
    }

    @GetMapping("/metrics/history/{serverId}")
    public List<MetricResponse> getHistory(
            @PathVariable String serverId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return metricService.getHistoricalMetrics(serverId, from, to);
    }

    @GetMapping("/metrics/latest")
    public List<MetricResponse> latestAcrossServers() {
        return metricService.getLatestAcrossServers();
    }

    @GetMapping("/alerts/{serverId}")
    public List<AlertDto> getAlerts(
            @PathVariable String serverId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        if (from != null && to != null) {
            return alertService.getAlertsBetween(serverId, from, to);
        }
        return alertService.getRecentAlerts(serverId);
    }
}
