package com.quicksight.communication;

import com.quicksight.alerts.entity.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final List<NotificationSender> notificationSenders;



    public void sendNotification(Alert alert) {
        log.info("Dispatching notifications for alert ID: {}", alert.getId());
        for (NotificationSender sender : notificationSenders) {
            try {
                sender.send(alert);
            } catch (Exception e) {
                log.error("Failed to send notification using {}: {}", sender.getClass().getSimpleName(), e.getMessage(), e);
            }
        }
    }
}