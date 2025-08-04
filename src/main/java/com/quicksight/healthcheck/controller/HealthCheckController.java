package com.quicksight.healthcheck.controller;


import com.quicksight.healthcheck.service.HealthCheckLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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


}
