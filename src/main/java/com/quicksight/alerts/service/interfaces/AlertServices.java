package com.quicksight.alerts.service.interfaces;

import com.quicksight.alerts.dto.AlertActionLogResponse;

import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.model.Alert;
import com.quicksight.alerts.model.AlertSeverity;

import java.util.List;

public interface AlertServices {

    //done
    Alert createAndSaveAlert(String title, String message, AlertSeverity severity, Long serviceId);

    void acknowledgeAlert(Long alertId, String userId, String notes);

    void resolveAlert(Long alertId, String userId, String notes);

    boolean tryAutoResolveOpenAlert(Long serviceId);

    //done
    List<AlertResponse> getAllAlerts();

    AlertResponse getAlertById(Long id);

    List<AlertActionLogResponse> getAlertLogs(Long alertId);

    //done
    List<AlertResponse> getAlertsByProjectId(Long projectId);
}
