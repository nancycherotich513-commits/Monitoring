package com.quicksight.alerts.dto;

import com.quicksight.alerts.model.AlertSeverity;
import com.quicksight.alerts.model.AlertStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AlertResponseDto(
        Long id,
        String message,
        String title,
        AlertSeverity severity,
        AlertStatus status,
        LocalDateTime timestamp,
        String projectName,
        String serviceName
) {}


