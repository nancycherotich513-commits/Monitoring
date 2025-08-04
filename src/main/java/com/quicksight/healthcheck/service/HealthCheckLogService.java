package com.quicksight.healthcheck.service;

import com.quicksight.healthcheck.dto.LatencyHistoryResponse;
import com.quicksight.healthcheck.entity.HealthCheckLog;
import com.quicksight.healthcheck.entity.HealthCheckLogArchive;
import com.quicksight.healthcheck.repository.HealthCheckLogArchiveRepository;
import com.quicksight.healthcheck.repository.HealthCheckLogRepository;
import com.quicksight.project.repository.ProjectRepository;
import com.quicksight.services.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class HealthCheckLogService {

    private final ProjectRepository projectRepository;
    private final ServiceRepository serviceRepository;
    private final HealthCheckLogRepository healthCheckLogRepository;
    private final HealthCheckLogArchiveRepository healthCheckLogArchiveRepository;

    private static final String DATABASE_TIMEZONE_ID = "Africa/Nairobi";

    public long getTotalProjects() {
        return projectRepository.count();
    }

    public long getTotalServices() {
        return serviceRepository.count();
    }

    public List<LatencyHistoryResponse> getLatencyHistoryForService(Long serviceId, String timeRange) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of(DATABASE_TIMEZONE_ID));
        LocalDateTime startTime = resolveTimeRangeStart(now, timeRange);

        // Fetch logs from both main and archive tables
        List<HealthCheckLog> recentLogs = healthCheckLogRepository
                .findByServiceIdAndTimestampBetweenOrderByTimestampAsc(serviceId, startTime, now);

        List<HealthCheckLogArchive> archivedLogs = healthCheckLogArchiveRepository
                .findByServiceIdAndTimestampBetween(serviceId, startTime, now);

        // Map both to LatencyHistoryResponse
        List<LatencyHistoryResponse> recentResponses = recentLogs.stream()
                .map(log -> mapToResponse(log.getTimestamp(), log.getLatency()))
                .toList();

        List<LatencyHistoryResponse> archivedResponses = archivedLogs.stream()
                .map(log -> mapToResponse(log.getTimestamp(), log.getLatency()))
                .toList();

        // Merge, sort, return
        return Stream.concat(archivedResponses.stream(), recentResponses.stream())
                .sorted(Comparator.comparing(LatencyHistoryResponse::getTimestamp))
                .collect(Collectors.toList());
    }

    private LocalDateTime resolveTimeRangeStart(LocalDateTime now, String timeRange) {
        if (timeRange == null) {
            return now.minusHours(1);
        }

        return switch (timeRange) {
            case "30m" -> now.minusMinutes(30);
            case "24h" -> now.minusHours(24);
            case "7d" -> now.minusDays(7);
            default -> now.minusHours(1);
        };
    }


    private LatencyHistoryResponse mapToResponse(LocalDateTime timestamp, Integer latency) {
        Instant instant = timestamp.atZone(ZoneId.of(DATABASE_TIMEZONE_ID)).toInstant();
        return new LatencyHistoryResponse(instant, latency);
    }
}
