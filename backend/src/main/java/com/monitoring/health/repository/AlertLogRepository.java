package com.monitoring.health.repository;

import com.monitoring.health.model.AlertLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface AlertLogRepository extends MongoRepository<AlertLog, String> {

    List<AlertLog> findTop100ByServerIdOrderByTimestampDesc(String serverId);

    List<AlertLog> findByServerIdAndTimestampBetweenOrderByTimestampDesc(String serverId, Instant from, Instant to);
}
