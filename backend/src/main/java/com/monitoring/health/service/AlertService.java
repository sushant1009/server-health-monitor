package com.monitoring.health.service;

import com.monitoring.health.config.MonitorProperties;
import com.monitoring.health.dto.AlertDto;
import com.monitoring.health.model.AlertLog;
import com.monitoring.health.model.ServerMetric;
import com.monitoring.health.repository.AlertLogRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class AlertService {

    private final AlertLogRepository alertLogRepository;
    private final MonitorProperties monitorProperties;

    public AlertService(AlertLogRepository alertLogRepository, MonitorProperties monitorProperties) {
        this.alertLogRepository = alertLogRepository;
        this.monitorProperties = monitorProperties;
    }

    public List<AlertDto> evaluateAndStoreAlerts(ServerMetric metric) {
        List<AlertDto> alerts = new ArrayList<>();
        if (metric.getCpuUsagePercent() > monitorProperties.getThresholds().getCpuUsagePercent()) {
            alerts.add(createAlert(metric.getServerId(), "HIGH", "CPU usage exceeded threshold: " + metric.getCpuUsagePercent() + "%"));
        }
        if (metric.getMemoryUsagePercent() > monitorProperties.getThresholds().getMemoryUsagePercent()) {
            alerts.add(createAlert(metric.getServerId(), "HIGH", "Memory usage exceeded threshold: " + metric.getMemoryUsagePercent() + "%"));
        }
        return alerts;
    }

    public List<AlertDto> getRecentAlerts(String serverId) {
        return alertLogRepository.findTop100ByServerIdOrderByTimestampDesc(serverId)
                .stream()
                .map(alert -> new AlertDto(alert.getId(), alert.getServerId(), alert.getSeverity(), alert.getMessage(), alert.getTimestamp()))
                .toList();
    }

    public List<AlertDto> getAlertsBetween(String serverId, Instant from, Instant to) {
        return alertLogRepository.findByServerIdAndTimestampBetweenOrderByTimestampDesc(serverId, from, to)
                .stream()
                .map(alert -> new AlertDto(alert.getId(), alert.getServerId(), alert.getSeverity(), alert.getMessage(), alert.getTimestamp()))
                .toList();
    }

    private AlertDto createAlert(String serverId, String severity, String message) {
        AlertLog log = new AlertLog();
        log.setServerId(serverId);
        log.setSeverity(severity);
        log.setMessage(message);
        log.setTimestamp(Instant.now());
        AlertLog saved = alertLogRepository.save(log);
        return new AlertDto(saved.getId(), saved.getServerId(), saved.getSeverity(), saved.getMessage(), saved.getTimestamp());
    }
}
