package com.quicksight.services.service;

import com.quicksight.project.repository.ProjectRepository;
import com.quicksight.project.entity.Project;
import com.quicksight.healthcheck.repository.HealthCheckLogRepository;
import com.quicksight.services.repository.ServiceRepository;
import com.quicksight.services.dto.ServiceResponse;
import com.quicksight.services.dto.ServiceRequest;
import com.quicksight.healthcheck.entity.HealthCheckLog;
import com.quicksight.services.entity.ServiceEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final ProjectRepository projectRepository;
    private final HealthCheckLogRepository healthCheckLogRepository;

    @Transactional
    public ServiceEntity addServiceToProject(Long projectId, ServiceRequest serviceRequest) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));


        String serviceHost = serviceRequest.getHost();
        boolean userProjectIp = Boolean.TRUE.equals(serviceRequest.getUseProjectIp());

        if (userProjectIp || serviceHost == null || serviceHost.isEmpty()) {
            serviceHost = project.getIpAddress();
            userProjectIp = true;
        }

        ServiceEntity serviceEntity = ServiceEntity.builder()
                .serviceName(serviceRequest.getServiceName())
                .host(serviceHost)
                .port(serviceRequest.getPort())
                .useProjectIp(userProjectIp)
                .status("UNKNOWN")
                .project(project)
                .consecutiveFailures(0)
                .consecutiveTimeouts(0)
                .consecutiveHighLatencyCount(0)
                .build();

        return serviceRepository.save(serviceEntity);
    }

    @Transactional(readOnly = true)
    public ServiceResponse getServiceDetailsByIdAndProjectId(Long projectId, Long serviceId) {
        ServiceEntity service = serviceRepository.findByIdAndProjectId(serviceId, projectId)
                .orElseThrow(() -> new EntityNotFoundException("Service with ID " + serviceId + " not found in project " + projectId));

        Optional<HealthCheckLog> latestLogOptional = healthCheckLogRepository.findTopByServiceIdOrderByTimestampDesc(serviceId);
        return mapToServiceDetailsDto(service, latestLogOptional);
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getAllServiceDetailsByProjectId(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project with ID " + projectId + " not found");
        }

        List<ServiceEntity> services = serviceRepository.findByProjectId(projectId);
        return services.stream()
                .map(service -> {
                    Optional<HealthCheckLog> latestLogOptional = healthCheckLogRepository.findTopByServiceIdOrderByTimestampDesc(service.getId());
                    return mapToServiceDetailsDto(service, latestLogOptional);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ServiceEntity updateService(Long projectId, Long serviceId, ServiceRequest serviceRequest) {
        ServiceEntity existingService = serviceRepository.findByIdAndProjectId(serviceId, projectId)
                .orElseThrow(() -> new EntityNotFoundException("Service with ID " + serviceId + " not found in project " + projectId));

        Project project = existingService.getProject();

        // Determine if we should use the project IP address
        String serviceHost = serviceRequest.getHost();
        boolean useProjectIp = Boolean.TRUE.equals(serviceRequest.getUseProjectIp());

        if (useProjectIp || serviceHost == null || serviceHost.isEmpty()) {
            serviceHost = project.getIpAddress();
            useProjectIp = true;
        }


        existingService.setServiceName(serviceRequest.getServiceName());
        existingService.setHost(serviceHost);
        existingService.setPort(serviceRequest.getPort());
        existingService.setUseProjectIp(useProjectIp);

        return serviceRepository.save(existingService);
    }

    @Transactional
    public void deleteServiceFromProject(Long projectId, Long serviceId) {
        ServiceEntity serviceEntity = serviceRepository.findByIdAndProjectId(serviceId, projectId)
                .orElseThrow(() -> new EntityNotFoundException("Service with ID " + serviceId + " not found in project " + projectId));

        healthCheckLogRepository.deleteByServiceId(serviceId);
        serviceRepository.delete(serviceEntity);
    }

    private ServiceResponse mapToServiceDetailsDto(ServiceEntity service, Optional<HealthCheckLog> latestLogOptional) {
        ServiceResponse.ServiceResponseBuilder builder = ServiceResponse.builder()
                .id(service.getId())
                .serviceName(service.getServiceName())
                .host(service.getHost())
                .useProjectIp(service.getUseProjectIp())
                .createdAt(service.getCreatedAt())
                .updatedAt(service.getUpdatedAt())
                .port(service.getPort());


        latestLogOptional.ifPresentOrElse(
                latestLog -> builder.status(latestLog.getStatus())
                        .lastChecked(latestLog.getTimestamp())
                        .details(latestLog.getDetails())
                        .latency(latestLog.getLatency()),
                () -> builder.status("UNKNOWN")
                        .details("No health check has been performed yet.")
        );

        return builder.build();
    }

    public ServiceEntity getServiceByIdAndProjectId(Long projectId, Long serviceId) {
        return serviceRepository.findByIdAndProjectId(serviceId, projectId)
                .orElseThrow(() -> new EntityNotFoundException("Service with ID " + serviceId + " not found in project " + projectId));
    }
}