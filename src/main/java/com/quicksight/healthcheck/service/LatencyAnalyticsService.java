package com.quicksight.healthcheck.service;

import com.quicksight.healthcheck.entity.HealthCheckLog;
import com.quicksight.healthcheck.repository.HealthCheckLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LatencyAnalyticsService {

    private final HealthCheckLogRepository logRepository;

    public List<Map<String, Object>> getLatencyForLastMinutes(Long serviceId, int minutes) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusMinutes(minutes);

        List<HealthCheckLog> logs = logRepository.findByServiceIdAndTimestampBetweenOrderByTimestampAsc(
                serviceId, start, now);

        // Prepare time series response: [{ timestamp, latency }]
        List<Map<String, Object>> result = new ArrayList<>();
        for (HealthCheckLog log : logs) {
            Map<String, Object> point = new HashMap<>();
            point.put("timestamp", log.getTimestamp());
            point.put("latency", log.getLatency());
            result.add(point);
        }

        return result;
    }
}
