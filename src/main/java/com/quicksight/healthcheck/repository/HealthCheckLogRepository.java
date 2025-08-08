package com.quicksight.healthcheck.repository;

import com.quicksight.healthcheck.entity.HealthCheckLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthCheckLogRepository  extends JpaRepository<HealthCheckLog, Long> {

    // Find logs by service ID and time range (ordered by timestamp)
    List<HealthCheckLog> findByServiceIdAndTimestampBetweenOrderByTimestampAsc(
            Long serviceId,
            LocalDateTime startTime,
            LocalDateTime endTime);

    // Find logs by service ID and time range
    List<HealthCheckLog> findByServiceIdAndTimestampBetween(
            Long serviceId,
            LocalDateTime startTime,
            LocalDateTime endTime);

    // Find logs older than the specified time
    List<HealthCheckLog> findByTimestampBefore(LocalDateTime cutoffTime);

    // Get average latency for a service in a given time range
    @Query("SELECT AVG(h.latency) FROM HealthCheckLog h WHERE h.service.id = ?1 AND h.timestamp BETWEEN ?2 AND ?3")
    Double getAverageLatencyByServiceIdAndTimeRange(Long serviceId, LocalDateTime startTime, LocalDateTime endTime);

    List<HealthCheckLog> findByServiceIdInAndTimestampBetween(
            List<Long> serviceIds,
            LocalDateTime from,
            LocalDateTime to
    );

    Optional<HealthCheckLog> findTopByServiceIdOrderByTimestampDesc(Long serviceId);

    void deleteByServiceId(Long serviceId);




}
