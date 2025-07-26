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
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long>, JpaSpecificationExecutor<Alert> {



    // Fetch alerts for a project through service.project
    @Query("SELECT a FROM Alert a WHERE a.service.project.id = :projectId ORDER BY a.timestamp DESC")
    List<Alert> findByProjectId(@Param("projectId") Long projectId);



    Optional<Alert> findTopByServiceIdAndStatusInOrderByTimestampDesc(Long serviceId, List<AlertStatus> pending);
}
