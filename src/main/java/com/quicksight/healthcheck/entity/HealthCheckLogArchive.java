package com.quicksight.healthcheck.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "health_check_logs_archive")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthCheckLogArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long serviceId;
    private String serviceName;
    private String status;
    private LocalDateTime timestamp;
    private String details;
    private Integer latency;
}