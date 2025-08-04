package com.quicksight.healthcheck.service;

import com.quicksight.project.repository.ProjectRepository;
import com.quicksight.healthcheck.repository.HealthCheckLogRepository;
import com.quicksight.services.repository.ServiceRepository;
import com.quicksight.healthcheck.dto.LatencyHistoryResponse;
import com.quicksight.healthcheck.entity.HealthCheckLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HealthCheckLogService {

    private final ProjectRepository projectRepository;
    private final ServiceRepository serviceRepository;
    private final HealthCheckLogRepository healthCheckLogRepository;


    private final String DATABASE_TIMEZONE_ID = "Africa/Nairobi";

    public long getTotalProjects() {
        return projectRepository.count();
    }

    public long getTotalServices() {
        return serviceRepository.count();
    }

    public List<LatencyHistoryResponse> getLatencyHistoryForService(Long serviceId, String timeRange) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of(DATABASE_TIMEZONE_ID));
        LocalDateTime startTime = switch (timeRange) {
            case "7d" -> now.minusDays(7);
            case "1h" -> now.minusHours(1);
            case null, default -> now.minusHours(24);
        };

        List<HealthCheckLog> logs = healthCheckLogRepository.findByServiceIdAndTimestampBetweenOrderByTimestampAsc(
            serviceId,
            startTime,
            now
        );

        return logs.stream()
            .map(log -> {
                ZonedDateTime zonedDateTime = log.getTimestamp().atZone(ZoneId.of(DATABASE_TIMEZONE_ID));
                return new LatencyHistoryResponse(zonedDateTime.toInstant(), log.getLatency());
            })
            .collect(Collectors.toList());
    }
}