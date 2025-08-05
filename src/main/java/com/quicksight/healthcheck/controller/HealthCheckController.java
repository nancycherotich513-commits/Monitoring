package com.quicksight.healthcheck.controller;


import com.quicksight.healthcheck.dto.ProjectAnalyticsResponse;
import com.quicksight.healthcheck.service.HealthCheckLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "API for retrieving analytical data about projects and services")
@PreAuthorize("hasRole('ADMIN')")
public class HealthCheckController {

    private final HealthCheckLogService healthCheckLogService;

    @GetMapping("/total-projects")
    public ResponseEntity<Long> getTotalProjects() {
        return ResponseEntity.ok(healthCheckLogService.getTotalProjects());
    }

    @GetMapping("/total-services")
    public ResponseEntity<Long> getTotalServices() {
        return ResponseEntity.ok(healthCheckLogService.getTotalServices());
    }

    @GetMapping("/projects/{projectId}/analytics")
    public ResponseEntity<ProjectAnalyticsResponse> getProjectAnalytics(
            @PathVariable Long projectId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to
    ) {
        LocalDateTime fromDateTime = from != null ? from.atStartOfDay() : null;
        LocalDateTime toDateTime = to != null ? to.plusDays(1).atStartOfDay().minusNanos(1) : null;

        return ResponseEntity.ok(
                healthCheckLogService.getProjectAnalytics(projectId, fromDateTime, toDateTime)
        );
    }




}
