package com.quicksight.healthcheck.service;

import com.quicksight.healthcheck.repository.HealthCheckLogRepository;
import com.quicksight.services.repository.ServiceRepository;
import com.quicksight.healthcheck.entity.HealthCheckLog;
import com.quicksight.services.entity.ServiceEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ServiceStatsService {

    private final HealthCheckLogRepository healthCheckLogRepository;
    private final ServiceRepository serviceRepository;

    //  Average latency over all time
    public double getAverageLatency(Long serviceId) {
        List<HealthCheckLog> logs = healthCheckLogRepository.findByServiceId(serviceId);
        if (logs.isEmpty()) return 0;

        DoubleSummaryStatistics stats = logs.stream()
                .filter(log -> log.getLatency() != null && log.getLatency() >= 0)
                .mapToDouble(HealthCheckLog::getLatency)
                .summaryStatistics();

        return stats.getAverage();
    }

    //  Average latency within a time window
    public double getAverageLatency(Long serviceId, Duration window) {
        LocalDateTime since = LocalDateTime.now().minus(window);
        List<HealthCheckLog> logs = healthCheckLogRepository.findByServiceIdAndTimestampAfter(serviceId, since);
        if (logs.isEmpty()) return 0;

        DoubleSummaryStatistics stats = logs.stream()
                .filter(log -> log.getLatency() != null && log.getLatency() >= 0)
                .mapToDouble(HealthCheckLog::getLatency)
                .summaryStatistics();

        return stats.getAverage();
    }

    // 📈 Uptime over all time
    public double getUptimePercentage(Long serviceId) {
        List<HealthCheckLog> logs = healthCheckLogRepository.findByServiceId(serviceId);
        if (logs.isEmpty()) return 0;

        long total = logs.size();
        long onlineCount = logs.stream()
                .filter(log -> "ONLINE".equals(log.getStatus()))
                .count();

        return (onlineCount * 100.0) / total;
    }

    //  Uptime within a time window
    public double getUptimePercentage(Long serviceId, Duration window) {
        LocalDateTime since = LocalDateTime.now().minus(window);
        long total = healthCheckLogRepository.countByServiceIdAndTimestampAfter(serviceId, since);
        if (total == 0) return 0;

        long onlineCount = healthCheckLogRepository.countByServiceIdAndStatusAndTimestampAfter(serviceId, "ONLINE", since);
        return (onlineCount * 100.0) / total;
    }

    //  Total health checks all time
    public long countTotalHealthChecks(Long serviceId) {
        return healthCheckLogRepository.countByServiceId(serviceId);
    }

    //  Failures all time
    public long countFailures(Long serviceId) {
        return healthCheckLogRepository.countByServiceIdAndStatusNot(serviceId, "ONLINE");
    }

    // Total health checks within a time window
    public long countTotalHealthChecks(Long serviceId, Duration window) {
        LocalDateTime since = LocalDateTime.now().minus(window);
        return healthCheckLogRepository.countByServiceIdAndTimestampAfter(serviceId, since);
    }

    // Failures within a time window
    public long countFailures(Long serviceId, Duration window) {
        LocalDateTime since = LocalDateTime.now().minus(window);
        long total = healthCheckLogRepository.countByServiceIdAndTimestampAfter(serviceId, since);
        long online = healthCheckLogRepository.countByServiceIdAndStatusAndTimestampAfter(serviceId, "ONLINE", since);
        return total - online;
    }

    public double getProjectAverageLatency(Long projectId, Duration window) {
        List<ServiceEntity> services = serviceRepository.findByProjectId(projectId);
        if (services.isEmpty()) return 0;

        double total = 0;
        int count = 0;

        for (ServiceEntity service : services) {
            double avgLatency = getAverageLatency(service.getId(), window);
            if (avgLatency > 0) {
                total += avgLatency;
                count++;
            }
        }

        return count > 0 ? total / count : 0;
    }

    public double getProjectUptimePercentage(Long projectId, Duration window) {
        List<ServiceEntity> services = serviceRepository.findByProjectId(projectId);
        if (services.isEmpty()) return 0;

        double total = 0;
        int count = 0;

        for (ServiceEntity service : services) {
            double uptime = getUptimePercentage(service.getId(), window);
            total += uptime;
            count++;
        }

        return count > 0 ? total / count : 0;
    }


    public List<Map<String, Object>> getLatencyTrend(Long serviceId, int days) {
        List<Map<String, Object>> trend = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime start = LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime end = start.plusDays(1).minusSeconds(1);

            List<HealthCheckLog> logs = healthCheckLogRepository.findByServiceIdAndTimestampBetween(serviceId, start, end);

            double avgLatency = logs.stream()
                    .filter(log -> log.getLatency() != null && log.getLatency() >= 0)
                    .mapToDouble(HealthCheckLog::getLatency)
                    .average()
                    .orElse(0);

            trend.add(Map.of(
                    "date", start.toLocalDate().toString(),
                    "averageLatencyMs", avgLatency
            ));
        }

        return trend;
    }

    public List<Map<String, Object>> getUptimeTrend(Long serviceId, int days) {
        List<Map<String, Object>> trend = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime start = LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime end = start.plusDays(1).minusSeconds(1);

            List<HealthCheckLog> logs = healthCheckLogRepository.findByServiceIdAndTimestampBetween(serviceId, start, end);

            long total = logs.size();
            long online = logs.stream().filter(log -> "ONLINE".equals(log.getStatus())).count();

            double uptime = total == 0 ? 0 : (online * 100.0) / total;

            trend.add(Map.of(
                    "date", start.toLocalDate().toString(),
                    "uptimePercentage", uptime
            ));
        }

        return trend;
    }
}
