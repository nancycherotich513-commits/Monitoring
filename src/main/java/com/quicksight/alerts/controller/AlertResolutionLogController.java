package com.quicksight.alerts.controller;

import com.quicksight.alerts.dto.AlertResolutionLogResponseDto;
import com.quicksight.alerts.service.AlertResolutionLogService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;


@RestController
@RequestMapping("/api/v1/alerts/logs")
@RequiredArgsConstructor
public class AlertResolutionLogController {

    private final AlertResolutionLogService alertResolutionLogService;

    @GetMapping
    @Operation(summary = "Fetch paginated alert logs with optional filters")
    public Page<AlertResolutionLogResponseDto> getAlertLogs(
            @RequestParam(required = false) String actionType, // "ACK" or "RESOLVED"
            @RequestParam(required = false) String performedBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("resolvedAt").descending());
        return alertResolutionLogService.getFilteredLogs(actionType, performedBy, startDate, endDate, pageable);
    }
}
