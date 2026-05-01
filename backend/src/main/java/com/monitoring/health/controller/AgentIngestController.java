package com.monitoring.health.controller;

import com.monitoring.health.dto.MetricIngestRequest;
import com.monitoring.health.dto.MetricResponse;
import com.monitoring.health.service.MetricService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class AgentIngestController {

    private final MetricService metricService;

    public AgentIngestController(MetricService metricService) {
        this.metricService = metricService;
    }

    @PostMapping("/metrics")
    @ResponseStatus(HttpStatus.CREATED)
    public MetricResponse ingestMetric(@Valid @RequestBody MetricIngestRequest request) {
        return metricService.ingestMetric(request);
    }
}
