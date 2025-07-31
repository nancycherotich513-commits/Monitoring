package com.quicksight.alerts.service;

import com.quicksight.Project.entity.Project;
import com.quicksight.Service.Repository.ServiceRepository;
import com.quicksight.Service.entity.ServiceEntity;
import com.quicksight.alerts.dto.AlertActionLogResponse;
import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.model.*;
import com.quicksight.alerts.repo.AlertActionLogRepository;
import com.quicksight.alerts.repo.AlertRepository;
import com.quicksight.alerts.service.interfaces.AlertService;
import com.quicksight.alerts.specs.AlertSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final AlertActionLogRepository actionLogRepository;
    private final ServiceRepository serviceRepository;

    //  1. TRIGGER NEW ALERT
    @Override
    @Transactional
    public Alert createAndSaveAlert(String title, String message, AlertSeverity severity, Long serviceId) {
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Service with ID " + serviceId + " not found"));

        Alert alert = Alert.builder()
                .title(title)
                .message(message)
                .severity(severity)
                .status(AlertStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .service(service)
                .project(service.getProject())
                .alertActionLogs(new ArrayList<>())
                .build();

        Alert savedAlert = alertRepository.save(alert);

        // we don't saved triggered alert as an alert action in db

        return alertRepository.save(savedAlert);
    }

    //2. GET ALERT
    @Override
    public List<AlertResponse> getAllAlerts() {
        return alertRepository.findAllByOrderByTimestampDesc().stream()
                .map(this::toAlertResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertResponse> getAlertsByProjectId(Long projectId) {
        return alertRepository.findByProjectIdOrderByTimestampDesc(projectId).stream()
                .map(this::toAlertResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AlertResponse getAlertById(Long id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Alert with ID " + id + " not found"));

        return toAlertResponse(alert);
    }

    //2. GET ALERT LOGS
    @Override
    public List<AlertActionLogResponse> getAlertLogs(Long alertId) {
        return actionLogRepository.findByAlertId(alertId).stream()
                .map(log -> AlertActionLogResponse.builder()
                        .actionType(log.getActionType())
                        .actionBy(log.getActionBy())
                        .notes(log.getNotes())
                        .timestamp(log.getTimestamp())
                        .build()
                )
                .toList();
    }

    //  3. ACKNOWLEDGE ALERT
    @Override
    @Transactional
    public void acknowledgeAlert(Long alertId, String userId, String notes) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found with ID: " + alertId));

        if (alert.getStatus() == AlertStatus.RESOLVED || alert.getStatus() == AlertStatus.AUTO_RESOLVED) {
            throw new IllegalStateException("Cannot acknowledge a resolved alert.");
        }

        alert.setStatus(AlertStatus.ACKNOWLEDGED);

        alert.getAlertActionLogs().add(AlertActionLog.builder()
                .alert(alert)
                .actionType(ActionType.ACKNOWLEDGED)
                .actionBy(userId)
                .timestamp(LocalDateTime.now())
                .notes(notes)
                .build());

        alertRepository.save(alert);
    }

    // 4. USER RESOLUTION
    @Override
    @Transactional
    public void resolveAlert(Long alertId, String userId, String notes) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found with ID: " + alertId));

        if (alert.getStatus() != AlertStatus.ACKNOWLEDGED) {
            throw new IllegalStateException("Only acknowledged alerts can be resolved manually.");
        }

        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());

        alert.getAlertActionLogs().add(AlertActionLog.builder()
                .alert(alert)
                .actionType(ActionType.RESOLVED)
                .actionBy(userId)
                .timestamp(LocalDateTime.now())
                .notes(notes)
                .build());

        alertRepository.save(alert);
    }

    //  5. AUTO RESOLVE (Service came back online without user intervention)
    @Override
    @Transactional
    public boolean tryAutoResolveOpenAlert(Long serviceId) {
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Service not found with ID: " + serviceId));

        if (!"ONLINE".equalsIgnoreCase(service.getStatus())) {
            return false;
        }

        Optional<Alert> optionalAlert = alertRepository
                .findTopByServiceIdAndStatusInOrderByTimestampDesc(
                        serviceId, List.of(AlertStatus.PENDING, AlertStatus.ACKNOWLEDGED)
                );

        if (optionalAlert.isEmpty()) {
            return false;
        }

        Alert alert = optionalAlert.get();

        if (alert.getStatus() == AlertStatus.PENDING) {
            alert.setStatus(AlertStatus.AUTO_RESOLVED);
            alert.setResolvedAt(LocalDateTime.now());

            alert.getAlertActionLogs().add(AlertActionLog.builder()
                    .alert(alert)
                    .actionType(ActionType.AUTO_RESOLVED)
                    .actionBy("SYSTEM")
                    .timestamp(LocalDateTime.now())
                    .notes("Automatically resolved — service came back ONLINE without acknowledgment.")
                    .build());

        } else if (alert.getStatus() == AlertStatus.ACKNOWLEDGED) {
            alert.setStatus(AlertStatus.RESOLVED);
            alert.setResolvedAt(LocalDateTime.now());

            alert.getAlertActionLogs().add(AlertActionLog.builder()
                    .alert(alert)
                    .actionType(ActionType.RESOLVED)
                    .actionBy("SYSTEM") //   acknowledger
                    .timestamp(LocalDateTime.now())
                    .notes("Service recovered after acknowledgment.")
                    .build());
        }

        alertRepository.save(alert);
        return true;
    }

    @Override
    public List<AlertResponse> getActiveAlerts() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(10);

        List<Alert> alerts = alertRepository.findAllByStatusInOrRecentlyResolved(
                List.of(AlertStatus.PENDING, AlertStatus.ACKNOWLEDGED),
                cutoffTime
        );

        return alerts.stream()
                .map(this::toAlertResponse)
                .collect(Collectors.toList());
    }

    // 6. FETCH ALERTS WITH OPTIONAL FILTERS & PAGINATION
    @Override
    public Page<AlertResponse> getFilteredAlerts(Long projectId,String projectName, AlertStatus status,  Pageable pageable) {

        Specification<Alert> spec = (root, query, cb) -> cb.conjunction();

        if (projectId != null) {
            spec = spec.and(AlertSpecifications.hasProjectId(projectId));
        }

        if (projectName != null) {
            spec = spec.and(AlertSpecifications.hasProjectName(projectName));
        }



        if (status != null) {
            spec = spec.and(AlertSpecifications.hasStatus(status));
        }

        return alertRepository.findAll(spec, pageable)
                .map(this::toAlertResponse);

    }

    //MAPPING ALERT TO ALERT RESPONSE
    public AlertResponse toAlertResponse(Alert alert) {
        ServiceEntity service = alert.getService();
        Project project = service.getProject();

        return AlertResponse.builder()
                .id(alert.getId())
                .title(alert.getTitle())
                .message(alert.getMessage())
                .severity(alert.getSeverity())
                .status(alert.getStatus())
                .timestamp(alert.getTimestamp())
                .serviceId(service.getId())
                .serviceName(service.getServiceName())
                .projectId(project.getId())
                .projectName(project.getProjectName())
                .actionLogs(alert.getAlertActionLogs().stream()
                        .map(log -> AlertActionLogResponse.builder()
                                .actionType(log.getActionType())
                                .actionBy(log.getActionBy())
                                .notes(log.getNotes())
                                .timestamp(log.getTimestamp())
                                .build())
                        .toList())
                .build();
    }


}
