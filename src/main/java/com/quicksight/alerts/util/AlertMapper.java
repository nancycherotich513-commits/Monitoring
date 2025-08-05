package com.quicksight.alerts.util;

import com.quicksight.project.entity.Project;
import com.quicksight.services.entity.ServiceEntity;
import com.quicksight.alerts.dto.AlertActionLogResponse;
import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.entity.Alert;
import org.springframework.stereotype.Component;

@Component
public class AlertMapper {
    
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