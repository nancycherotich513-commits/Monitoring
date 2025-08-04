package com.quicksight.healthcheck.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.quicksight.services.entity.ServiceEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "health_check_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthCheckLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    @JsonBackReference
    private ServiceEntity service;

    private String status;
    private LocalDateTime timestamp;
    private String details;
    private Integer latency;
}