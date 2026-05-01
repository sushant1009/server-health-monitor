package com.monitoring.health.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "server_metrics")
public class ServerMetric {

    @Id
    private String id;
    @Indexed
    private String serverId;
    @Indexed
    private Instant timestamp;
    private double cpuUsagePercent;
    private double memoryUsagePercent;
    private double diskUsagePercent;
    private List<ProcessMetric> topProcesses;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public double getCpuUsagePercent() {
        return cpuUsagePercent;
    }

    public void setCpuUsagePercent(double cpuUsagePercent) {
        this.cpuUsagePercent = cpuUsagePercent;
    }

    public double getMemoryUsagePercent() {
        return memoryUsagePercent;
    }

    public void setMemoryUsagePercent(double memoryUsagePercent) {
        this.memoryUsagePercent = memoryUsagePercent;
    }

    public double getDiskUsagePercent() {
        return diskUsagePercent;
    }

    public void setDiskUsagePercent(double diskUsagePercent) {
        this.diskUsagePercent = diskUsagePercent;
    }

    public List<ProcessMetric> getTopProcesses() {
        return topProcesses;
    }

    public void setTopProcesses(List<ProcessMetric> topProcesses) {
        this.topProcesses = topProcesses;
    }
}
