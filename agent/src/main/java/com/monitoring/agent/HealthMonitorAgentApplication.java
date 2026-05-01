package com.monitoring.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HealthMonitorAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthMonitorAgentApplication.class, args);
    }
}
