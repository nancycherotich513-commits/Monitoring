package com.quicksight.alerts.dto;

import com.quicksight.alerts.entity.AlertSeverity;
import com.quicksight.alerts.entity.AlertStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
public class AlertResponse {
    private Long id;
    private String title;
    private String message;
    private AlertSeverity severity;   // CRITICAL
    private AlertStatus status;     // PENDING, ACKNOWLEDGED, RESOLVED
    private LocalDateTime timestamp;

    private Long serviceId;
    private String serviceName;
    private Long projectId;
    private String projectName;

    private List<AlertActionLogResponse> actionLogs;
}
