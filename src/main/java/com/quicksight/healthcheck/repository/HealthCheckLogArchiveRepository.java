package com.quicksight.healthcheck.repository;

import com.quicksight.healthcheck.entity.HealthCheckLogArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HealthCheckLogArchiveRepository extends JpaRepository<HealthCheckLogArchive, Long> {
    
    List<HealthCheckLogArchive> findByServiceIdAndTimestampBetweenOrderByTimestampAsc(
            Long serviceId,
            LocalDateTime start,
            LocalDateTime end
    );
    
    long countByServiceIdAndStatusNot(Long serviceId, String status);
    
    long countByServiceIdAndTimestampBetween(Long serviceId, LocalDateTime start, LocalDateTime end);
    
    long countByServiceIdAndStatusAndTimestampBetween(
            Long serviceId, 
            String status, 
            LocalDateTime start, 
            LocalDateTime end
    );
}