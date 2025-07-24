package com.quicksight.alerts.dto;

import lombok.Data;

@Data
public class ResolveAlertRequestDto {
    private String resolvedBy;
    private String resolutionNote;
}
