package com.monitoring.health.repository;

import com.monitoring.health.model.ServerMetric;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ServerMetricRepository extends MongoRepository<ServerMetric, String> {

    Optional<ServerMetric> findTopByServerIdOrderByTimestampDesc(String serverId);

    List<ServerMetric> findByServerIdAndTimestampBetweenOrderByTimestampAsc(String serverId, Instant from, Instant to);

    List<ServerMetric> findTop200ByOrderByTimestampDesc();

    void deleteByTimestampBefore(Instant instant);
}
