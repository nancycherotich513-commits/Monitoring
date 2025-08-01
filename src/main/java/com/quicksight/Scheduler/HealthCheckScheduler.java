package com.quicksight.Scheduler;

import com.quicksight.Project.Repository.ProjectRepository;
import com.quicksight.Project.entity.Project;
import com.quicksight.Service.Repository.HealthCheckLogRepository;
import com.quicksight.Service.Repository.ServiceRepository;
import com.quicksight.Service.entity.HealthCheckLog;
import com.quicksight.Service.entity.ServiceEntity;
import com.quicksight.alerts.model.Alert;
import com.quicksight.alerts.model.AlertSeverity;
import com.quicksight.alerts.service.interfaces.AlertService;
import com.quicksight.communication.NotificationService;
import com.quicksight.socket.ServiceManagerSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class HealthCheckScheduler {

    private final ServiceRepository serviceRepository;
    private final HealthCheckLogRepository healthCheckLogRepository;
    private final ProjectRepository projectRepository;
    private final AlertService alertServices;
    private final NotificationService notificationService;
    private final ServiceManagerSocketHandler serviceManagerSocketHandler;

    private static final int CHECK_TIMEOUT_MS = 3000;
    private static final int FAILURE_ALERT_THRESHOLD = 3;

    @Scheduled(initialDelay = 3000, fixedRate = 30000)
    @Transactional
    public void performHealthChecksAndProjectUpdates() {
        log.info("Starting scheduled health check run...");
        List<ServiceEntity> services = serviceRepository.findAll();
        services.forEach(this::performServiceHealthCheck);
        log.info("Updating project statuses...");
        updateProjectStatuses();
        log.info("Health check and project status update run complete.");
    }

    private void performServiceHealthCheck(ServiceEntity service) {
        String oldStatus = service.getStatus();
        String newStatus;
        String details;
        String failureReason = null;
        int latency = -1;

        int currentFailures = service.getConsecutiveFailures();
        int currentTimeouts = service.getConsecutiveTimeouts();

        if (isInvalidConfiguration(service)) {
            newStatus = "CONFIG_ERROR";
            details = "Service host or port not configured.";
            currentFailures = 0;
            currentTimeouts = 0;
            latency = 0; // Set configuration errors to 0 latency
        } else {
            long startTime = System.nanoTime();
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(service.getHost(), service.getPort()), CHECK_TIMEOUT_MS);
                latency = (int) ((System.nanoTime() - startTime) / 1_000_000);
                latency = Math.min(latency, CHECK_TIMEOUT_MS);

                newStatus = "ONLINE";
                details = "Connection successful!";
                currentFailures = 0;
                currentTimeouts = 0;
                service.setConsecutiveHighLatencyCount(0);
                service.setLastLatency(latency);

            } catch (IOException e) {
                latency = (int) ((System.nanoTime() - startTime) / 1_000_000);

                // Set appropriate latency values based on error type
                switch (e) {
                    case UnknownHostException unknownHostException -> latency = 0; // DNS resolution failure = 0 latency
                    case ConnectException connectException -> latency = 0; // Connection refused = 0 latency
                    case SocketTimeoutException socketTimeoutException ->
                            latency = CHECK_TIMEOUT_MS; // Timeout = exactly the timeout value
                    default -> {
                    }
                }
                // For other errors, keep the actual measured time

                failureReason = mapFailureReason(e);
                details = String.format("Failed to connect to %s:%d — %s: %s",
                        service.getHost(), service.getPort(),
                        e.getClass().getSimpleName(), e.getMessage());

                currentFailures++;
                if (e instanceof SocketTimeoutException) currentTimeouts++;
                if (e instanceof UnknownHostException) currentFailures = FAILURE_ALERT_THRESHOLD;

                log.warn("Service {} has {} consecutive failures. Reason: {}",
                        service.getServiceName(), currentFailures, failureReason);

                newStatus = currentFailures >= FAILURE_ALERT_THRESHOLD ? "OFFLINE" : oldStatus;
            }
        }

        // Update service fields
        service.setConsecutiveFailures(currentFailures);
        service.setConsecutiveTimeouts(currentTimeouts);
        service.setStatus(newStatus);
        service.setLastLatency(latency);

        // Log health check
        healthCheckLogRepository.save(HealthCheckLog.builder()
                .service(service)
                .timestamp(LocalDateTime.now())
                .status(newStatus)
                .latency(latency)
                .details(details)
                .build());

        //  ALERTING LOGIC
        if ("OFFLINE".equals(newStatus) && !"OFFLINE".equals(oldStatus)) {
            if (!"OFFLINE".equals(service.getLastNotifiedStatus())) {
                Alert alert = alertServices.createAndSaveAlert(
                        "Service Offline",
                        service.getServiceName() + " is offline — Reason: " + failureReason,
                        AlertSeverity.CRITICAL,
                        service.getId());

                notificationService.sendNotification(alert);
                service.setLastNotifiedStatus("OFFLINE");
            }

        } else if ("ONLINE".equals(newStatus) && !"ONLINE".equals(oldStatus)) {
            // Try to resolve the previous alert before notifying
            boolean resolved = alertServices.tryAutoResolveOpenAlert(service.getId());

            // Send INFO notification — no new alert needed
            if (resolved || "OFFLINE".equals(service.getLastNotifiedStatus())) {
                notificationService.sendNotification(Alert.builder()
                        .title("Service Recovery")
                        .message(service.getServiceName() + " is back ONLINE.")
                        .severity(AlertSeverity.INFO)
                        .timestamp(LocalDateTime.now())
                        .service(service)
                        .build());
            }

            service.setLastNotifiedStatus("ONLINE");

        } else if ("ONLINE".equals(newStatus)) {
            // Reset stale notification state
            service.setLastNotifiedStatus(null);
        }

        serviceRepository.save(service);

        // Push update to frontend
        if (!newStatus.equals(oldStatus) || "ONLINE".equals(newStatus)) {
            serviceManagerSocketHandler.sendServiceStatusUpdate(
                    service.getServiceName(), newStatus, latency + "ms");
        }

        log.info("[{}:{}] Status: {}, Latency: {}ms — {}",
                service.getHost(), service.getPort(), newStatus, latency, details);
    }

    private void updateProjectStatuses() {
        List<Project> projects = projectRepository.findAll();
        for (Project project : projects) {
            String oldStatus = project.getProjectStatus();
            String newStatus = calculateProjectStatus(project.getServices());

            if (!newStatus.equals(oldStatus)) {
                log.info("Project '{}' (ID: {}) status changed: {} → {}",
                        project.getProjectName(), project.getId(), oldStatus, newStatus);

                project.setProjectStatus(newStatus);
                projectRepository.save(project);

                serviceManagerSocketHandler.sendProjectStatusUpdate(project.getProjectName(), newStatus);
            }
        }
    }

    private String calculateProjectStatus(Set<ServiceEntity> services) {
        if (services == null || services.isEmpty()) return "NO_SERVICES";

        long onlineCount = services.stream()
                .filter(s -> "ONLINE".equalsIgnoreCase(s.getStatus()))
                .count();

        if (onlineCount == services.size()) return "ONLINE";
        if (onlineCount == 0) return "OFFLINE";
        return "PARTIAL_OUTAGE";
    }

    private boolean isInvalidConfiguration(ServiceEntity service) {
        return service.getHost() == null || service.getHost().trim().isEmpty() || service.getPort() == null;
    }

    private String mapFailureReason(IOException e) {
        return switch (e) {
            case SocketTimeoutException ignored -> "Timeout";
            case ConnectException ignored -> "Connection Refused";
            case UnknownHostException ignored -> "Unknown Host";
            default -> "Network Unreachable";
        };
    }
}
