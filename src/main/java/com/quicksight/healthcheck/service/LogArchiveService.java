package com.quicksight.healthcheck.service;


import com.quicksight.healthcheck.entity.HealthCheckLog;
import com.quicksight.healthcheck.entity.HealthCheckLogArchive;
import com.quicksight.healthcheck.repository.HealthCheckLogArchiveRepository;
import com.quicksight.healthcheck.repository.HealthCheckLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogArchiveService {

    private final HealthCheckLogRepository healthCheckLogRepository;
    private final HealthCheckLogArchiveRepository archiveRepository;

    @Scheduled(cron = "0 5 * * * *")
    @Transactional
    public void archiveOldLogs() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime cutoffTime = now.minusHours(1);

        List<HealthCheckLog> oldLogs = healthCheckLogRepository.findByTimestampBefore(cutoffTime);

        if (!oldLogs.isEmpty()) {
            List<HealthCheckLogArchive> archiveEntities = oldLogs.stream()
                    .map(this::convertToArchive)
                    .collect(Collectors.toList());

            archiveRepository.saveAll(archiveEntities);
            healthCheckLogRepository.deleteAll(oldLogs);

            log.info("Archived {} logs older than {}", oldLogs.size(), cutoffTime);
        } else {
            log.info("No logs older than {} to archive", cutoffTime);
        }
    }


    private HealthCheckLogArchive convertToArchive(HealthCheckLog log) {
        return HealthCheckLogArchive.builder()
                .serviceId(log.getService().getId())
                .serviceName(log.getService().getServiceName())
                .status(log.getStatus())
                .timestamp(log.getTimestamp())
                .details(log.getDetails())
                .latency(log.getLatency())
                .build();
    }


}
