package com.quicksight.alerts.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AlertResolutionLogResponseDto(
        Long logId,
        String projectName,
        String serviceName,
        String alertMessage,
        String actionTaken,
        String performedBy,
        String note,
        LocalDateTime timestamp
) {}
