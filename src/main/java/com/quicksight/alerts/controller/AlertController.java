package com.quicksight.alerts.controller;

import com.quicksight.alerts.dto.AcknowledgeRequest;
import com.quicksight.alerts.dto.AlertActionLogResponse;
import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.dto.ResolveRequest;
import com.quicksight.alerts.service.interfaces.AlertService;
import com.quicksight.auth.entity.CustomUserDetails;
import com.quicksight.auth.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    // 1. Get all alerts, optionally filtered by projectId
    @Operation(summary = "Get all alerts")
    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAllAlerts(@RequestParam(required = false) Long projectId) {
        List<AlertResponse> alerts = (projectId != null)
                ? alertService.getAlertsByProjectId(projectId)
                : alertService.getAllAlerts();

        return ResponseEntity.ok(alerts);
    }


    // 2. Get action logs for a specific alert
    @Operation(summary = "Get action logs for an alert")
    @GetMapping("/{alertId}/logs")
    public ResponseEntity<List<AlertActionLogResponse>> getAlertLogs(@PathVariable Long alertId) {
        List<AlertActionLogResponse> logs = alertService.getAlertLogs(alertId);
        return ResponseEntity.ok(logs);
    }



    // 3. Acknowledge alert
    @Operation(summary = "Acknowledge an alert")
    @PostMapping("/{alertId}/acknowledge")
    public ResponseEntity<String> acknowledgeAlert(
            @PathVariable Long alertId,
            @RequestBody AcknowledgeRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        User user = userDetails.getUser();
        String fullName = user.getFirstName() + " " + user.getLastName();

        alertService.acknowledgeAlert(alertId, fullName, request.notes());
        return ResponseEntity.ok("Alert acknowledged successfully");
    }


    // 4. Resolve alert
    @Operation(summary = "Resolve an alert")
    @PostMapping("/{alertId}/resolve")
    public ResponseEntity<String> resolveAlert(
        @PathVariable Long alertId,
        @RequestBody ResolveRequest request,
        @AuthenticationPrincipal CustomUserDetails userDetails) {

    User user = userDetails.getUser();
    String fullName = user.getFirstName() + " " + user.getLastName();

    alertService.resolveAlert(alertId, fullName, request.feedback());
    return ResponseEntity.ok("Alert resolved successfully");

}

    @Operation(summary = "Get active alerts")
    @GetMapping("/active")
    public ResponseEntity<List<AlertResponse>> getDashboardAlerts() {
        return ResponseEntity.ok(alertService.getActiveAlerts());
    }


    // 5. Get paginated alerts
    @Operation(summary = "Get paginated alerts")
    @GetMapping("/paginated")
    public ResponseEntity<Page<AlertResponse>> getPaginatedAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable sortedPageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<AlertResponse> alerts = alertService.getAllAlertsPaginated(sortedPageable);
        return ResponseEntity.ok(alerts);
    }

    // 6. Get paginated alerts logs for specific alert
    @Operation(summary = "Get paginated action logs for an alert")
    @GetMapping("/{alertId}/logs/paginated")
    public ResponseEntity<Page<AlertActionLogResponse>> getAlertLogsPaginated(
            @PathVariable Long alertId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable sortedPageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<AlertActionLogResponse> logs = alertService.getAlertLogsPaginated(alertId, sortedPageable);
        return ResponseEntity.ok(logs);
    }



} 