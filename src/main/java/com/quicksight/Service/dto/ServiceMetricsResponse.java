package com.quicksight.Service.dto;

public record ServiceMetricsResponse(
    double averageLatency,
    double uptimePercentage,
    long totalChecks,
    long totalFailures
) {}
