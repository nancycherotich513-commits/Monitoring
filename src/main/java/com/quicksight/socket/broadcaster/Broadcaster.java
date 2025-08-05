package com.quicksight.socket.broadcaster;

import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.entity.Alert;

import java.util.List;

public interface Broadcaster {
    void broadcastAlertUpdate(Alert alert, List<AlertResponse> recentAlerts);
    void broadcastServiceStatus(String serviceName, String status, String latency);
    void broadcastProjectStatus(String projectName, String status);
}
