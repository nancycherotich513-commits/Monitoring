package com.quicksight.alerts.controller;

import com.quicksight.alerts.dto.*;
import com.quicksight.alerts.model.AlertSeverity;
import com.quicksight.alerts.model.AlertStatus;
import com.quicksight.alerts.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @Operation(summary = "Fetch latest 5 alerts (most recent first)")
    @GetMapping("/recent")
    public List<AlertResponseDto> getRecentAlerts() {
        return alertService.getRecentAlerts();
    }

    @Operation(summary = "Fetch all alerts for a specific project")
    @GetMapping("/project/{projectId}")
    public List<AlertResponseDto> getAlertsForProject(@PathVariable Long projectId) {
        return alertService.getAlertsForProject(projectId);
    }

    @Operation(summary = "Fetch all alerts for a specific service")
    @GetMapping("/service/{serviceId}")
    public List<AlertResponseDto> getAlertsForService(@PathVariable Long serviceId) {
        return alertService.getAlertsForService(serviceId);
    }


    @Operation(summary = "Fetch all alerts by status (ACTIVE, ACKNOWLEDGED, RESOLVED)")
    @GetMapping("/status/{status}")
    public List<AlertResponseDto> getAlertsByStatus(@PathVariable AlertStatus status) {
        return alertService.getAlertsByStatus(status);
    }

    @Operation(summary = "Acknowledge an active alert")
    @PostMapping("/{alertId}/acknowledge")
    public void acknowledgeAlert(@PathVariable Long alertId, @RequestBody AcknowledgeAlertRequestDto request) {
        alertService.acknowledgeAlert(alertId, request.getAcknowledgedBy(), request.getComment());
    }

    @GetMapping("/count")
    @Operation(summary = "Get alert count based on severity and status")
    public ResponseEntity<Map<String, Long>> getAlertCount(
            @RequestParam(required = false) AlertSeverity severity,
            @RequestParam(required = false) AlertStatus status) {

        Long count = alertService.countAlerts(severity, status);
        return ResponseEntity.ok(Map.of("count", count));
    }


    @Operation(summary = "Fetch alerts with optional filters, pagination, and sorting")
    @GetMapping("/filter")
    public Page<AlertResponseDto> getAlerts(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) AlertSeverity severity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp,desc") String sort
    ) {
        String[] sortParts = sort.split(",");
        String sortField = sortParts[0];
        Sort.Direction direction = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        return alertService.getAlerts(projectId, serviceId, status, severity, pageable);
    }


}
