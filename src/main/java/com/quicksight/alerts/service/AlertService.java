package com.quicksight.alerts.service;

import com.quicksight.Service.Repository.ServiceRepository;
import com.quicksight.Service.entity.ServiceEntity;
import com.quicksight.alerts.dto.AlertResponseDto;
import com.quicksight.alerts.model.Alert;
import com.quicksight.alerts.model.AlertSeverity;
import com.quicksight.alerts.model.AlertSpecifications;
import com.quicksight.alerts.model.AlertStatus;
import com.quicksight.alerts.repo.AlertRepository;
import com.quicksight.communication.NotificationService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final AlertResolutionLogService alertResolutionLogService;
    private final ServiceRepository serviceRepository;


    @Transactional
    public Alert createAndSaveAlert(String title, String message, AlertSeverity severity, Long serviceId) {
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        boolean hasActive = alertRepository.findByServiceIdAndStatus(serviceId, AlertStatus.PENDING)
                .stream()
                .anyMatch(existing -> existing.getSeverity() == severity && existing.getMessage().equals(message));

        if (hasActive) {
            throw new RuntimeException("An active alert for this issue already exists.");
        }

        Alert alert = new Alert();
        alert.setTitle(title);
        alert.setMessage(message);
        alert.setSeverity(severity);
        alert.setStatus(severity == AlertSeverity.INFO ? AlertStatus.RESOLVED : AlertStatus.PENDING);
        alert.setTimestamp(LocalDateTime.now());
        alert.setService(service);
        alertRepository.save(alert);

        if (severity == AlertSeverity.INFO) {
            alertResolutionLogService.createResolutionLog(alert, "SYSTEM", "Auto-resolved info alert.");
        }

        return alert;
    }


    // ----------------------- Query methods ----------------------------

    @Transactional(readOnly = true)
    public List<AlertResponseDto> getRecentAlerts() {
        return alertRepository.findTop5ByOrderByTimestampDesc()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlertResponseDto> getAlertsForProject(Long projectId) {
        return alertRepository.findByProjectId(projectId)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<AlertResponseDto> getAlertsForService(Long serviceId) {
        List<Alert> alerts = alertRepository.findByServiceId(serviceId);
        return alerts.stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlertResponseDto> getAlertsByStatus(AlertStatus status) {
        return alertRepository.findByStatusOrderByTimestampDesc(status)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    // ----------------------- Acknowledge + Resolve methods  ----------------------------

    @Transactional
    public void acknowledgeAlert(Long alertId, String acknowledgedBy, String comment) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        if (alert.getStatus() != AlertStatus.PENDING) return;

        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        alertRepository.save(alert);

        if (comment != null && !comment.isBlank()) {
            alertResolutionLogService.addAcknowledgementNote(alert, acknowledgedBy, comment);
        }
    }

    @Transactional(readOnly = true)
    public Long countAlerts(AlertSeverity severity, AlertStatus status) {
        return alertRepository.countBySeverityAndStatus(severity, status);
    }

    @Transactional
    public void resolveAlert(Long alertId, String resolvedBy, String resolutionNote) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        alert.setStatus(AlertStatus.RESOLVED);
        alertRepository.save(alert);

        alertResolutionLogService.createResolutionLog(alert, resolvedBy, resolutionNote);
    }

    @Transactional(readOnly = true)
    public Page<AlertResponseDto> getAlerts(Long projectId, Long serviceId, AlertStatus status, AlertSeverity severity, Pageable pageable) {
        Specification<Alert> spec = Specification.allOf();

        if (projectId != null) spec = spec.and(AlertSpecifications.hasProjectId(projectId));
        if (serviceId != null)  spec = spec.and(AlertSpecifications.hasServiceId(serviceId));
        if (status != null)     spec = spec.and(AlertSpecifications.hasStatus(status));
        if (severity != null)   spec = spec.and(AlertSpecifications.hasSeverity(severity));

        return alertRepository.findAll(spec, pageable)
                .map(this::mapToResponseDto);
    }



    // ---------------------- Mapping helper ----------------------------

    private AlertResponseDto mapToResponseDto(Alert alert) {
        return AlertResponseDto.builder()
                .id(alert.getId())
                .message(alert.getMessage())
                .severity(alert.getSeverity())
                .status(alert.getStatus())
                .timestamp(alert.getTimestamp())
                .serviceName(alert.getService().getServiceName())
                .projectName(alert.getService().getProject() != null ? alert.getService().getProject().getProjectName() : null)
                .build();
    }

}
