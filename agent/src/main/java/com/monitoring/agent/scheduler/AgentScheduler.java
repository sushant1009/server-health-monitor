package com.monitoring.agent.scheduler;

import com.monitoring.agent.config.AgentProperties;
import com.monitoring.agent.dto.MetricIngestRequest;
import com.monitoring.agent.service.BackendPushService;
import com.monitoring.agent.service.OshiCollectorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class AgentScheduler {

    private final AgentProperties properties;
    private final OshiCollectorService collectorService;
    private final BackendPushService backendPushService;

    public AgentScheduler(AgentProperties properties,
                          OshiCollectorService collectorService,
                          BackendPushService backendPushService) {
        this.properties = properties;
        this.collectorService = collectorService;
        this.backendPushService = backendPushService;
    }

    @Scheduled(fixedRateString = "${agent.push-interval-ms:5000}")
    public void collectAndPush() {
        MetricIngestRequest request = new MetricIngestRequest(
                properties.getServerId(),
                Instant.now(),
                collectorService.cpuUsagePercent(),
                collectorService.memoryUsagePercent(),
                collectorService.diskUsagePercent(),
                collectorService.topCpuProcesses(5)
        );

        backendPushService.pushMetric(request);
    }
}
