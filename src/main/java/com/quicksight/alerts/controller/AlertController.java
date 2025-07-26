package com.quicksight.alerts.controller;

import com.quicksight.alerts.dto.AcknowledgeRequest;
import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.dto.ResolveRequest;
import com.quicksight.alerts.service.interfaces.AlertServices;
import com.quicksight.auth.entity.CustomUserDetails;
import com.quicksight.auth.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertServices alertServices;

    // 1. Get all alerts, optionally filtered by projectId
    @Operation(summary = "Get all alerts")
    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAllAlerts(@RequestParam(required = false) Long projectId) {
        List<AlertResponse> alerts = (projectId != null)
                ? alertServices.getAlertsByProjectId(projectId)
                : alertServices.getAllAlerts();

        return ResponseEntity.ok(alerts);
    }

    // 2. Get single alert with logs
//    @GetMapping("/{alertId}")
//    public ResponseEntity<AlertResponse> getAlertById(@PathVariable Long alertId) {
//        AlertResponse response = alertServices.getAlertWithLogs(alertId);
//        return ResponseEntity.ok(response);
//    }

    // 3. Acknowledge alert
    @PostMapping("/{alertId}/acknowledge")
    public ResponseEntity<String> acknowledgeAlert(
            @PathVariable Long alertId,
            @RequestBody AcknowledgeRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        User user = userDetails.getUser();
        String fullName = user.getFirstName() + " " + user.getLastName();

        alertServices.acknowledgeAlert(alertId, fullName, request.notes());
        return ResponseEntity.ok("Alert acknowledged successfully");
    }


    // 4. Resolve alert
@PostMapping("/{alertId}/resolve")
public ResponseEntity<String> resolveAlert(
        @PathVariable Long alertId,
        @RequestBody ResolveRequest request,
        @AuthenticationPrincipal CustomUserDetails userDetails) {

    User user = userDetails.getUser();
    String fullName = user.getFirstName() + " " + user.getLastName();

    alertServices.resolveAlert(alertId, fullName, request.feedback());
    return ResponseEntity.ok("Alert resolved successfully");
}
} 