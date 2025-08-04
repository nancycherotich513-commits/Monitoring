package com.quicksight.healthcheck.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class LatencyHistoryResponse {
    private Instant timestamp;
    private Integer latencyMs;
}
