package com.monitoring.health.service;

import com.monitoring.health.dto.AlertDto;
import com.monitoring.health.dto.MetricIngestRequest;
import com.monitoring.health.dto.MetricResponse;
import com.monitoring.health.model.ServerMetric;
import com.monitoring.health.repository.ServerMetricRepository;
import com.monitoring.health.utils.MetricMapper;
import com.monitoring.health.websocket.MetricWebSocketPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class MetricService {

    private final ServerMetricRepository metricRepository;
    private final AlertService alertService;
    private final MetricWebSocketPublisher webSocketPublisher;

    public MetricService(ServerMetricRepository metricRepository,
                         AlertService alertService,
                         MetricWebSocketPublisher webSocketPublisher) {
        this.metricRepository = metricRepository;
        this.alertService = alertService;
        this.webSocketPublisher = webSocketPublisher;
    }

    public MetricResponse ingestMetric(MetricIngestRequest request) {
        ServerMetric entity = MetricMapper.toEntity(request);
        ServerMetric saved = metricRepository.save(entity);
        MetricResponse response = MetricMapper.toResponse(saved);
        List<AlertDto> alerts = alertService.evaluateAndStoreAlerts(saved);
        webSocketPublisher.publishMetric(response);
        webSocketPublisher.publishAlerts(saved.getServerId(), alerts);
        return response;
    }

    public MetricResponse getLatestMetric(String serverId) {
        return metricRepository.findTopByServerIdOrderByTimestampDesc(serverId)
                .map(MetricMapper::toResponse)
                .orElse(null);
    }

    public List<MetricResponse> getHistoricalMetrics(String serverId, Instant from, Instant to) {
        return metricRepository.findByServerIdAndTimestampBetweenOrderByTimestampAsc(serverId, from, to)
                .stream()
                .map(MetricMapper::toResponse)
                .toList();
    }

    public List<MetricResponse> getLatestAcrossServers() {
        return metricRepository.findTop200ByOrderByTimestampDesc().stream()
                .map(MetricMapper::toResponse)
                .toList();
    }

    public void purgeOlderThan(Instant threshold) {
        metricRepository.deleteByTimestampBefore(threshold);
    }
}
