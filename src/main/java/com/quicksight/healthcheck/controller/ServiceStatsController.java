package com.quicksight.healthcheck.controller;

import com.quicksight.healthcheck.service.ServiceStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/services/stats")
@RequiredArgsConstructor
public class ServiceStatsController {

    private final ServiceStatsService serviceStatsService;


    @GetMapping("/average-latency/{serviceId}")
    public Map<String, Object> getAverageLatency(
            @PathVariable Long serviceId,
            @RequestParam(required = false) String window
    ) {
        double avgLatency = (window != null)
                ? serviceStatsService.getAverageLatency(serviceId, parseDuration(window))
                : serviceStatsService.getAverageLatency(serviceId);

        return Map.of(
                "serviceId", serviceId,
                "averageLatencyMs", avgLatency
        );
    }

    @GetMapping("/uptime-percentage/{serviceId}")
    public Map<String, Object> getUptimePercentage(
            @PathVariable Long serviceId,
            @RequestParam(required = false) String window
    ) {
        double uptime = (window != null)
                ? serviceStatsService.getUptimePercentage(serviceId, parseDuration(window))
                : serviceStatsService.getUptimePercentage(serviceId);

        return Map.of(
                "serviceId", serviceId,
                "uptimePercentage", uptime
        );
    }

    @GetMapping("/project-average-latency/{projectId}")
    public Map<String, Object> getProjectAverageLatency(
            @PathVariable Long projectId,
            @RequestParam(required = false) String window
    ) {
        double avgLatency = (window != null)
                ? serviceStatsService.getProjectAverageLatency(projectId, parseDuration(window))
                : serviceStatsService.getProjectAverageLatency(projectId, Duration.ofDays(30)); // default 30d

        return Map.of(
                "projectId", projectId,
                "averageLatencyMs", avgLatency
        );
    }

    @GetMapping("/project-uptime-percentage/{projectId}")
    public Map<String, Object> getProjectUptimePercentage(
            @PathVariable Long projectId,
            @RequestParam(required = false) String window
    ) {
        double uptime = (window != null)
                ? serviceStatsService.getProjectUptimePercentage(projectId, parseDuration(window))
                : serviceStatsService.getProjectUptimePercentage(projectId, Duration.ofDays(30)); // default 30d

        return Map.of(
                "projectId", projectId,
                "uptimePercentage", uptime
        );
    }

    private Duration parseDuration(String window) {
        if (window == null) return Duration.ofDays(30);

        switch (window.toLowerCase()) {
            case "24h": return Duration.ofHours(24);
            case "7d":  return Duration.ofDays(7);
            case "30d": return Duration.ofDays(30);
            default: throw new IllegalArgumentException("Unsupported window: " + window);
        }
    }

    @GetMapping("/latency-trend/{serviceId}")
    public List<Map<String, Object>> getLatencyTrend(
            @PathVariable Long serviceId,
            @RequestParam(defaultValue = "7") int days
    ) {
        return serviceStatsService.getLatencyTrend(serviceId, days);
    }

    @GetMapping("/uptime-trend/{serviceId}")
    public List<Map<String, Object>> getUptimeTrend(
            @PathVariable Long serviceId,
            @RequestParam(defaultValue = "7") int days
    ) {
        return serviceStatsService.getUptimeTrend(serviceId, days);
    }

}
