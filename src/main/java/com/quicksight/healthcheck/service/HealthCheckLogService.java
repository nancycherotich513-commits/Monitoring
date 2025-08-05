package com.quicksight.healthcheck.service;

import com.quicksight.healthcheck.dto.LatencyHistoryResponse;
import com.quicksight.healthcheck.dto.ProjectAnalyticsResponse;
import com.quicksight.healthcheck.entity.HealthCheckLog;
import com.quicksight.healthcheck.entity.HealthCheckLogArchive;
import com.quicksight.healthcheck.repository.HealthCheckLogArchiveRepository;
import com.quicksight.healthcheck.repository.HealthCheckLogRepository;
import com.quicksight.project.repository.ProjectRepository;
import com.quicksight.services.entity.ServiceEntity;
import com.quicksight.services.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class HealthCheckLogService {

    private final ProjectRepository projectRepository;
    private final ServiceRepository serviceRepository;
    private final HealthCheckLogRepository healthCheckLogRepository;
    private final HealthCheckLogArchiveRepository archiveRepository;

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

        List<HealthCheckLogArchive> archivedLogs = archiveRepository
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
            case "30d" -> now.minusDays(30);
            default -> now.minusHours(1);
        };
    }


    private LatencyHistoryResponse mapToResponse(LocalDateTime timestamp, Integer latency) {
        Instant instant = timestamp.atZone(ZoneId.of(DATABASE_TIMEZONE_ID)).toInstant();
        return new LatencyHistoryResponse(instant, latency);
    }

    private List<HealthCheckLog> fetchLogsForServices(List<ServiceEntity> services, LocalDateTime from, LocalDateTime to) {
        List<Long> serviceIds = services.stream().map(ServiceEntity::getId).toList();

        List<HealthCheckLog> liveLogs =
                healthCheckLogRepository.findByServiceIdInAndTimestampBetween(serviceIds, from, to);

        List<HealthCheckLogArchive> archived =
                archiveRepository.findByServiceIdInAndTimestampBetween(serviceIds, from, to);

        return Stream.concat(
                liveLogs.stream(),
                archived.stream().map(this::convertToHealthCheckLog)
        ).toList();
    }


    public ProjectAnalyticsResponse getProjectAnalytics(Long projectId, LocalDateTime from, LocalDateTime to) {
        LocalDateTime now = LocalDateTime.now();
        if (to == null) to = now;
        if (from == null) from = to.minusHours(1);

        List<ServiceEntity> services = serviceRepository.findByProjectId(projectId);
        if (services.isEmpty()) {
            return new ProjectAnalyticsResponse(projectId, 0, 0, 0, from, to);
        }

        List<HealthCheckLog> logs = fetchLogsForServices(services, from, to);
        Map<Long, List<HealthCheckLog>> logsByService = logs.stream()
                .collect(Collectors.groupingBy(log -> log.getService().getId()));

        double totalUptimePercent = 0;
        double totalLatency = 0;
        long latencySamples = 0;

        for (ServiceEntity service : services) {
            List<HealthCheckLog> serviceLogs = logsByService.getOrDefault(service.getId(), List.of());

            long totalChecks = serviceLogs.size();
            long upChecks = serviceLogs.stream().filter(log -> "ONLINE".equals(log.getStatus())).count();

            double uptimePercent = totalChecks > 0 ? (upChecks * 100.0) / totalChecks : 0;
            totalUptimePercent += uptimePercent;

            for (HealthCheckLog log : serviceLogs) {
                if (log.getLatency() != null) {
                    totalLatency += log.getLatency();
                    latencySamples++;
                }
            }
        }

        double avgUptime = totalUptimePercent / services.size();
        double avgLatency = latencySamples > 0 ? totalLatency / latencySamples : 0;

        return new ProjectAnalyticsResponse(projectId, avgUptime, avgLatency, services.size(), from, to);
    }


    private HealthCheckLog convertToHealthCheckLog(HealthCheckLogArchive archive) {
        HealthCheckLog log = new HealthCheckLog();
        log.setTimestamp(archive.getTimestamp());
        log.setStatus(archive.getStatus());
        log.setLatency(archive.getLatency());
        log.setService(new ServiceEntity(archive.getServiceId()));
        return log;
    }

}
