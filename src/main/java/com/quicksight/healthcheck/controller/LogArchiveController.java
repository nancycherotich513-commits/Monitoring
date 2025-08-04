package com.quicksight.healthcheck.controller;

import com.quicksight.healthcheck.service.LogArchiveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/logs/archive")
@RequiredArgsConstructor
public class LogArchiveController {

    private final LogArchiveService logArchiveService;

    @PostMapping("/run")
    public ResponseEntity<String> runArchiverManually() {
        logArchiveService.archiveOldLogs();
        return ResponseEntity.ok("Log archiving triggered successfully.");
    }
}
