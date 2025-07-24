package com.quicksight.alerts.repo;

import com.quicksight.alerts.model.Alert;
import com.quicksight.alerts.model.AlertStatus;
import com.quicksight.alerts.model.AlertSeverity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long>, JpaSpecificationExecutor<Alert> {

    // Find recent alerts
    List<Alert> findTop5ByOrderByTimestampDesc();

    // Find all alerts for a given service
    List<Alert> findByServiceId(Long serviceId);

    // Find alerts for a service with a specific status
    List<Alert> findByServiceIdAndStatus(Long serviceId, AlertStatus status);

    // Find alerts by severity
    List<Alert> findBySeverityOrderByTimestampDesc(AlertSeverity severity);

    // Find all alerts by status (ordered recent first)
    List<Alert> findByStatusOrderByTimestampDesc(AlertStatus status);

    // Fetch alerts for a project through service.project
    @Query("SELECT a FROM Alert a WHERE a.service.project.id = :projectId ORDER BY a.timestamp DESC")
    List<Alert> findByProjectId(@Param("projectId") Long projectId);

    // Find all alerts ordered by time descending
    List<Alert> findAllByOrderByTimestampDesc();

    @Query("SELECT COUNT(a) FROM Alert a " +
            "WHERE (:severity IS NULL OR a.severity = :severity) " +
            "AND (:status IS NULL OR a.status = :status)")
    Long countBySeverityAndStatus(@Param("severity") AlertSeverity severity,
                                  @Param("status") AlertStatus status);

}
