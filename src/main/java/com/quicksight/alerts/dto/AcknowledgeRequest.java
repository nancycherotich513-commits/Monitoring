package com.quicksight.alerts.dto;


import io.swagger.v3.oas.annotations.media.Schema;

public record AcknowledgeRequest(
        @Schema(description = "Optional message from the user acknowledging the alert")
        String notes
) {}
