package com.quicksight.alerts.controller;

import com.quicksight.alerts.dto.ResolveAlertRequestDto;
import com.quicksight.alerts.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alerts/resolutions")
@RequiredArgsConstructor
public class AlertResolutionController {

    private final AlertService alertService;

    @Operation(summary = "Resolve an alert, providing who resolved it and a resolution note")
    @PostMapping("/{alertId}/resolve")
    public void resolveAlert(@PathVariable Long alertId, @RequestBody ResolveAlertRequestDto request) {
        alertService.resolveAlert(alertId, request.getResolvedBy(), request.getResolutionNote());
    }
}
