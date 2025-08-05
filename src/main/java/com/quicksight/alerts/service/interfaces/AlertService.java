package com.quicksight.alerts.service.interfaces;

import com.quicksight.alerts.dto.AlertActionLogResponse;

import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.entity.Alert;
import com.quicksight.alerts.entity.AlertSeverity;
import com.quicksight.alerts.entity.AlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AlertService {

    //done
    Alert createAndSaveAlert(String title, String message, AlertSeverity severity, Long serviceId);

    void acknowledgeAlert(Long alertId, String userId, String notes);

    void resolveAlert(Long alertId, String userId, String notes);

    boolean tryAutoResolveOpenAlert(Long serviceId);

    //done
    List<AlertResponse> getAllAlerts();

    AlertResponse getAlertById(Long id);

    //done
    List<AlertActionLogResponse> getAlertLogs(Long alertId);

    //done
    List<AlertResponse> getAlertsByProjectId(Long projectId);

    List<AlertResponse> getActiveAlerts();


    Page<AlertResponse> getFilteredAlerts(Long projectId, String projectName, AlertStatus status, Pageable pageable);

    List<AlertResponse> getRecentAlerts(Long projectId);

}
