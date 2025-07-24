package com.quicksight.Project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectStatusUpdateDTO {
    private Long projectId;
    private String projectName;
    private String projectStatus; // "ONLINE", "OFFLINE", "PARTIAL_OUTAGE", "NO_SERVICES"
    private LocalDateTime timestamp;
    private long totalServices; // Number of services in the project
    private long healthyServices;
}