package com.monitoring.agent.service;

import com.monitoring.agent.config.AgentProperties;
import com.monitoring.agent.dto.MetricIngestRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class BackendPushService {

    private static final Logger log = LoggerFactory.getLogger(BackendPushService.class);

    private final AgentProperties properties;
    private final RestClient restClient;

    public BackendPushService(AgentProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().baseUrl(properties.getBackendUrl()).build();
    }

    public void pushMetric(MetricIngestRequest request) {
        int attempts = Math.max(1, properties.getRetry().getMaxAttempts());
        long backoffMs = Math.max(0, properties.getRetry().getBackoffMs());

        for (int i = 1; i <= attempts; i++) {
            try {
                var requestSpec = restClient.post()
                        .uri("/api/agent/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(request);

                if (properties.getAuth().isEnabled() && !properties.getAuth().getBearerToken().isBlank()) {
                    requestSpec = requestSpec.header("Authorization", "Bearer " + properties.getAuth().getBearerToken());
                }

                requestSpec.retrieve().toBodilessEntity();
                return;
            } catch (Exception ex) {
                log.warn("Push attempt {} failed for serverId {}", i, properties.getServerId(), ex);
                if (i == attempts) {
                    log.error("Giving up after {} attempts", attempts, ex);
                } else if (backoffMs > 0) {
                    try {
                        Thread.sleep(backoffMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
    }
}
