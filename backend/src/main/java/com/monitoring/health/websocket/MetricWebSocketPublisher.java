package com.monitoring.health.websocket;

import com.monitoring.health.dto.AlertDto;
import com.monitoring.health.dto.MetricResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MetricWebSocketPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public MetricWebSocketPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publishMetric(MetricResponse metric) {
        messagingTemplate.convertAndSend("/topic/metrics/" + metric.serverId(), metric);
    }

    public void publishAlerts(String serverId, List<AlertDto> alerts) {
        if (!alerts.isEmpty()) {
            messagingTemplate.convertAndSend("/topic/alerts/" + serverId, alerts);
        }
    }
}
