package com.monitoring.health.scheduler;

import com.monitoring.health.config.MonitorProperties;
import com.monitoring.health.service.MetricService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataRetentionScheduler {

    private final MetricService metricService;
    private final MonitorProperties monitorProperties;

    public DataRetentionScheduler(MetricService metricService, MonitorProperties monitorProperties) {
        this.metricService = metricService;
        this.monitorProperties = monitorProperties;
    }

    @Scheduled(fixedDelayString = "${monitor.scheduler-rate-ms:5000}")
    public void purgeOldMetrics() {
        Instant threshold = Instant.now().minusSeconds(monitorProperties.getRetentionHours() * 3600L);
        metricService.purgeOlderThan(threshold);
    }
}
