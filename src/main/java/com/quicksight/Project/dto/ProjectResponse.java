package com.quicksight.Project.dto;

import com.quicksight.Service.dto.ServiceResponse;
import lombok.Builder;
import lombok.Data;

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
}
