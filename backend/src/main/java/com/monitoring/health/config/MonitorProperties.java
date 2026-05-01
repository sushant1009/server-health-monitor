package com.monitoring.health.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "monitor")
public class MonitorProperties {

    private long schedulerRateMs = 5000L;
    private int retentionHours = 24;
    private Thresholds thresholds = new Thresholds();

    public static class Thresholds {
        private double cpuUsagePercent = 80.0;
        private double memoryUsagePercent = 75.0;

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
    }

    public long getSchedulerRateMs() {
        return schedulerRateMs;
    }

    public void setSchedulerRateMs(long schedulerRateMs) {
        this.schedulerRateMs = schedulerRateMs;
    }

    public int getRetentionHours() {
        return retentionHours;
    }

    public void setRetentionHours(int retentionHours) {
        this.retentionHours = retentionHours;
    }

    public Thresholds getThresholds() {
        return thresholds;
    }

    public void setThresholds(Thresholds thresholds) {
        this.thresholds = thresholds;
    }
}
