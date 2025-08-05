package com.quicksight.communication;

import com.quicksight.alerts.entity.Alert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LogNotificationSender implements NotificationSender {

    @Override
    public void send(Alert alert) {
        // Notification log.
        log.info("--- NEW NOTIFICATION ---");
        log.info("  Severity:  {}", alert.getSeverity());
        log.info("  Service:   {}", alert.getService().getServiceName());
        log.info("  Message:   {}", alert.getMessage());
        log.info("  Timestamp: {}", alert.getTimestamp());
        log.info("---------------------------");
    }
}