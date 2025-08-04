package com.quicksight.healthcheck.dto;

public record ServiceMetricsResponse(
    double averageLatency,
    double uptimePercentage,
    long totalChecks,
    long totalFailures
) {}
