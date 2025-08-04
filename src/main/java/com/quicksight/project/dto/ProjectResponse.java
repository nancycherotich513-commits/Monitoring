package com.quicksight.project.dto;

import com.quicksight.services.dto.ServiceResponse;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ProjectResponse {
    private Long id;
    private String projectName;
    private String ipAddress;
    private String description;
    private String projectStatus;
    private List<ServiceResponse> services;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
