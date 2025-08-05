package com.quicksight.alerts.repo;

import com.quicksight.alerts.entity.AlertActionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertActionLogRepository extends JpaRepository<AlertActionLog, Long> {
    List<AlertActionLog> findByAlertId(Long alertId);

      //paginated
    Page<AlertActionLog> findByAlertId(Long alertId, Pageable pageable);
}
