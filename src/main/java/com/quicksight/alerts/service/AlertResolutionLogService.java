package com.quicksight.alerts.service;

import com.quicksight.alerts.dto.AlertResolutionLogResponseDto;
import com.quicksight.alerts.model.Alert;
import com.quicksight.alerts.model.AlertResolutionLog;
import com.quicksight.alerts.model.AlertResolutionLogSpecifications;
import com.quicksight.alerts.repo.AlertResolutionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AlertResolutionLogService {

    private final AlertResolutionLogRepository alertResolutionLogRepository;

    @Transactional
    public void createResolutionLog(Alert alert, String resolvedBy, String resolutionNote) {
        AlertResolutionLog log = AlertResolutionLog.builder()
                .alert(alert)
                .resolvedBy(resolvedBy)
                .resolvedAt(LocalDateTime.now())
                .resolutionNote(resolutionNote)
                .build();
        alertResolutionLogRepository.save(log);
    }

    @Transactional
    public void addAcknowledgementNote(Alert alert, String acknowledgedBy, String note) {

        AlertResolutionLog log = AlertResolutionLog.builder()
                .alert(alert)
                .resolvedBy(acknowledgedBy)
                .resolvedAt(LocalDateTime.now())
                .resolutionNote(note)
                .build();
        alertResolutionLogRepository.save(log);
    }



    @Transactional(readOnly = true)
    public Page<AlertResolutionLogResponseDto> getFilteredLogs(
            String actionType,
            String performedBy,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {
        Specification<AlertResolutionLog> spec = AlertResolutionLogSpecifications.filterLogs(
                actionType, performedBy, startDate, endDate
        );

        return alertResolutionLogRepository.findAll(spec, pageable)
                .map(this::mapToLogResponseDto);
    }

    private AlertResolutionLogResponseDto mapToLogResponseDto(AlertResolutionLog log) {
        return AlertResolutionLogResponseDto.builder()
                .logId(log.getId())
                .projectName(log.getAlert().getService().getProject().getProjectName())
                .serviceName(log.getAlert().getService().getServiceName())
                .alertMessage(log.getAlert().getMessage())
                .actionTaken(resolveActionFromNote(log.getResolutionNote()))
                .performedBy(log.getResolvedBy())
                .note(log.getResolutionNote())
                .timestamp(log.getResolvedAt())
                .build();
    }

    private String resolveActionFromNote(String note) {
        if (note != null && note.startsWith("[ACK]")) return "Acknowledged";
        return "Resolved";
    }
}
