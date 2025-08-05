package com.quicksight.alerts.dto;

import com.quicksight.alerts.entity.ActionType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Builder
@Data
public class AlertActionLogResponse {
    private ActionType actionType; // TRIGGERED, ACKNOWLEDGED, RESOLVED
    private String actionBy;
    private String notes;
    private LocalDateTime timestamp;
}
