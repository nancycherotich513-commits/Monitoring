package com.quicksight.services.repository;

import com.quicksight.services.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {
    List<ServiceEntity> findByProjectId(Long projectId);
    Optional<ServiceEntity> findByIdAndProjectId(Long serviceId, Long projectId);
}