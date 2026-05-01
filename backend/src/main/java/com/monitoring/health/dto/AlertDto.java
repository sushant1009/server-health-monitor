package com.monitoring.health.dto;

import java.time.Instant;

public record AlertDto(
        String id,
        String serverId,
        String severity,
        String message,
        Instant timestamp
) {
}
