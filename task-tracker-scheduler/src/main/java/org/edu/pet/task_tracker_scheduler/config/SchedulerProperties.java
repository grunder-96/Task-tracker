package org.edu.pet.task_tracker_scheduler.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.time.ZoneId;

@ConfigurationProperties(prefix = "app.scheduler")
public record SchedulerProperties(ZoneId zone, int retryAttempts, int retryBatchSize, Duration retryDelay) {

}