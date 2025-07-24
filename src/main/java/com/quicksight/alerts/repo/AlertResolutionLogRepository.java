package com.quicksight.alerts.repo;


import com.quicksight.alerts.model.AlertResolutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface AlertResolutionLogRepository extends JpaRepository<AlertResolutionLog, Long>, JpaSpecificationExecutor<AlertResolutionLog> {

}
