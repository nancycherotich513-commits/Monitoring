package com.quicksight.alerts.dto;

import lombok.Data;

@Data
public class AcknowledgeAlertRequestDto {
    private String acknowledgedBy;
    private String comment; // optional note
}
