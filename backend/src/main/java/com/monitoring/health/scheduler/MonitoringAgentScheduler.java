package com.monitoring.health.scheduler;

import com.monitoring.health.dto.MetricIngestRequest;
import com.monitoring.health.service.OshiMetricCollectorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;

@Component
public class MonitoringAgentScheduler {

    private static final Logger log = LoggerFactory.getLogger(MonitoringAgentScheduler.class);

    private final OshiMetricCollectorService collectorService;
    private final RestClient restClient;

    @Value("${agent.server-id:local-agent}")
    private String serverId;

    public MonitoringAgentScheduler(OshiMetricCollectorService collectorService,
                                    @Value("${agent.backend-url:http://localhost:8080}") String backendUrl) {
        this.collectorService = collectorService;
        this.restClient = RestClient.builder().baseUrl(backendUrl).build();
    }

    @Scheduled(fixedRateString = "${monitor.scheduler-rate-ms:5000}")
    public void collectAndPush() {
        MetricIngestRequest request = new MetricIngestRequest(
                serverId,
                Instant.now(),
                collectorService.getCpuUsagePercent(),
                collectorService.getMemoryUsagePercent(),
                collectorService.getDiskUsagePercent(),
                collectorService.getTopCpuProcesses(5)
        );

        int attempts = 3;
        for (int i = 1; i <= attempts; i++) {
            try {
                restClient.post()
                        .uri("/api/agent/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(request)
                        .retrieve()
                        .toBodilessEntity();
                return;
            } catch (Exception ex) {
                log.warn("Agent push attempt {} failed for server {}", i, serverId, ex);
                if (i == attempts) {
                    log.error("Failed to push metric after {} attempts", attempts, ex);
                }
            }
        }
    }
}
