package com.quicksight.healthcheck.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record ProjectAnalyticsResponse(
        Long projectId,
        double averageUptimePercent,
        double averageLatency,
        int serviceCount,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDateTime from,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDateTime to
) {}
