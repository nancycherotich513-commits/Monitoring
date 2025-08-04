package com.quicksight.services.controller;

import com.quicksight.healthcheck.dto.LatencyHistoryResponse;
import com.quicksight.services.dto.ServiceResponse;
import com.quicksight.healthcheck.dto.ServiceMetricsResponse;
import com.quicksight.services.dto.ServiceRequest;
import com.quicksight.services.entity.ServiceEntity;
import com.quicksight.healthcheck.service.HealthCheckLogService;
import com.quicksight.services.service.ServiceService;
import com.quicksight.healthcheck.service.ServiceStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/services")
@RequiredArgsConstructor
@Tag(name = "Services", description = "Service management endpoints")
public class ServiceController {

    private final ServiceService serviceService;
    private final HealthCheckLogService healthCheckLogService;
    private final ServiceStatsService statsService;


    @Operation(summary = "Add a service to a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Service added successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceEntity> addServiceToProject(@PathVariable Long projectId, @Valid @RequestBody ServiceRequest serviceRequest) {
        ServiceEntity addedService = serviceService.addServiceToProject(projectId, serviceRequest);
        return new ResponseEntity<>(addedService, HttpStatus.CREATED);
    }

    @Operation(summary = "Get all services for a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Services retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ServiceResponse>> getAllServicesByProjectId(@PathVariable Long projectId) {
        List<ServiceResponse> services = serviceService.getAllServiceDetailsByProjectId(projectId);
        return ResponseEntity.ok(services);
    }

    @Operation(summary = "Get a specific service by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Service found"),
            @ApiResponse(responseCode = "404", description = "Service or project not found")
    })
    @GetMapping("/{serviceId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ServiceResponse> getServiceDetails(
            @PathVariable Long projectId,
            @PathVariable Long serviceId) {
        ServiceResponse service = serviceService.getServiceDetailsByIdAndProjectId(projectId, serviceId);
        return ResponseEntity.ok(service);
    }


    @GetMapping("/{serviceId}/latency-history")
    public ResponseEntity<List<LatencyHistoryResponse>> getLatencyHistory(
            @PathVariable Long projectId,
            @PathVariable Long serviceId,
            @RequestParam(name = "range", defaultValue = "24h") String timeRange) {

        List<LatencyHistoryResponse> history = healthCheckLogService.getLatencyHistoryForService(serviceId, timeRange);
        return ResponseEntity.ok(history);
    }

    @Operation(summary = "Update an existing service's details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Service updated successfully"),
            @ApiResponse(responseCode = "404", description = "Service or project not found")
    })
    @PutMapping("/{serviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceEntity> updateService(
            @PathVariable Long projectId,
            @PathVariable Long serviceId,
            @Valid @RequestBody ServiceRequest serviceRequest) {
        ServiceEntity updatedService = serviceService.updateService(projectId, serviceId, serviceRequest);
        return ResponseEntity.ok(updatedService);
    }

    @Operation(summary = "Delete a service from a project")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Service deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Service or project not found")
    })
    @DeleteMapping("/{serviceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteServiceFromProject(@PathVariable Long projectId, @PathVariable Long serviceId) {
        serviceService.deleteServiceFromProject(projectId, serviceId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get all the services metrics for a project")
    @GetMapping("/{serviceId}/metrics")
    public ResponseEntity<ServiceMetricsResponse> getServiceMetrics(
            @PathVariable Long projectId,
            @PathVariable Long serviceId) {

        serviceService.getServiceByIdAndProjectId(projectId, serviceId);

        ServiceMetricsResponse metrics = new ServiceMetricsResponse(
                statsService.getAverageLatency(serviceId),
                statsService.getUptimePercentage(serviceId),
                statsService.countTotalHealthChecks(serviceId),
                statsService.countFailures(serviceId)
        );

        return ResponseEntity.ok(metrics);
    }

}