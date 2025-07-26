package com.quicksight.alerts.repo;

import com.quicksight.alerts.model.AlertActionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertActionLogRepository extends JpaRepository<AlertActionLog, Long> {
    List<AlertActionLog> findByAlertId(Long alertId);
}
