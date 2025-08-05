package com.quicksight.healthcheck.repository;

import com.quicksight.healthcheck.entity.HealthCheckLogArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HealthCheckLogArchiveRepository extends JpaRepository<HealthCheckLogArchive, Long> {

    // Find archive logs by service ID and time range
    List<HealthCheckLogArchive> findByServiceIdAndTimestampBetween(
            Long serviceId,
            LocalDateTime startTime,
            LocalDateTime endTime);

    // Get average latency for archived service logs in a given time range
    Double findAverageLatencyByServiceIdAndTimestampBetween(
            Long serviceId,
            LocalDateTime startTime,
            LocalDateTime endTime);

    List<HealthCheckLogArchive> findByServiceIdInAndTimestampBetween(
            List<Long> serviceIds,
            LocalDateTime from,
            LocalDateTime to
    );

}
