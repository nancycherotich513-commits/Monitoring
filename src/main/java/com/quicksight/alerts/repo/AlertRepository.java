package com.quicksight.alerts.repo;

import com.quicksight.alerts.model.Alert;
import com.quicksight.alerts.model.AlertStatus;
import com.quicksight.alerts.model.AlertSeverity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long>, JpaSpecificationExecutor<Alert> {



    // Fetch alerts for a project through service.project
    @Query("SELECT a FROM Alert a WHERE a.service.project.id = :projectId ORDER BY a.timestamp DESC")
    List<Alert> findByProjectIdOrderByTimestampDesc(@Param("projectId") Long projectId);

    List<Alert> findAllByOrderByTimestampDesc();


    @Query("""
    SELECT a FROM Alert a
    WHERE a.status IN :activeStatuses
       OR ((a.status = 'RESOLVED' OR a.status = 'AUTO_RESOLVED') AND a.resolvedAt >= :cutoffTime)
    ORDER BY a.timestamp DESC
""")
    List<Alert> findAllByStatusInOrRecentlyResolved(
            @Param("activeStatuses") List<AlertStatus> activeStatuses,
            @Param("cutoffTime") LocalDateTime cutoffTime
    );


    //paginated for system alert logs
    Page<Alert> findAllByOrderByTimestampDesc(Pageable pageable);


    @Query("""
  SELECT a FROM Alert a
  WHERE (:projectId IS NULL OR a.project.id = :projectId)
    AND a.timestamp >= :cutoff
  ORDER BY a.timestamp DESC
""")
    List<Alert> findRecentAlerts(@Param("projectId") Long projectId, @Param("cutoff") LocalDateTime cutoff);



    Optional<Alert> findTopByServiceIdAndStatusInOrderByTimestampDesc(Long serviceId, List<AlertStatus> pending);
}
