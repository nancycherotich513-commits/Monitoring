package com.quicksight.healthcheck.repository;

import com.quicksight.healthcheck.entity.HealthCheckLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthCheckLogRepository extends JpaRepository<HealthCheckLog, Long> {

    Optional<HealthCheckLog> findTopByServiceIdOrderByTimestampDesc(Long serviceId);

    void deleteByServiceId(Long serviceId);

    List<HealthCheckLog> findByServiceIdAndTimestampBetweenOrderByTimestampAsc(
            Long serviceId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<HealthCheckLog> findByServiceId(Long serviceId);

    long countByServiceId(Long serviceId);

    long countByServiceIdAndStatusNot(Long serviceId, String status);

    long countByServiceIdAndTimestampAfter(Long serviceId, LocalDateTime since);

    long countByServiceIdAndStatusAndTimestampAfter(Long serviceId, String status, LocalDateTime since);

    List<HealthCheckLog> findByServiceIdAndTimestampAfter(Long serviceId, LocalDateTime since);

    List<HealthCheckLog> findByServiceIdAndTimestampBetween(Long serviceId, LocalDateTime start, LocalDateTime end);

}
