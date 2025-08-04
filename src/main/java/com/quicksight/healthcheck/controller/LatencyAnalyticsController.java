package com.quicksight.healthcheck.controller;

import com.quicksight.healthcheck.service.LatencyAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/latency")
@RequiredArgsConstructor
public class LatencyAnalyticsController {

    private final LatencyAnalyticsService latencyAnalyticsService;

    @GetMapping("/service/{serviceId}")
    public List<Map<String, Object>> getServiceLatencyLast30Minutes(
            @PathVariable Long serviceId,
            @RequestParam(defaultValue = "30") int minutes
    ) {
        return latencyAnalyticsService.getLatencyForLastMinutes(serviceId, minutes);
    }
}
