package com.quicksight.Service.dto;

import java.time.LocalDateTime;

public record HealthCheckLogResponse(
    Long id,
    Long serviceId,
    String serviceName,
    String status,
    LocalDateTime timestamp,
    String details,
    Integer latency
) {}
