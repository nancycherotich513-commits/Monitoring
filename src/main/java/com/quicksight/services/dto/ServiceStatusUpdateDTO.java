package com.quicksight.services.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceStatusUpdateDTO {
    private Long serviceId;
    private String serviceName;
    private String status;
    private Long projectId;
    private String projectName;
    private int latency;
    private String details;
    private LocalDateTime timestamp;
}