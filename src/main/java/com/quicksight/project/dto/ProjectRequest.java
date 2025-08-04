package com.quicksight.project.dto;

import com.quicksight.services.dto.ServiceRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectRequest {
    @NotBlank(message = "Project name is mandatory")
    private String projectName;
    private String description;
    private String ipAddress;
    private String projectStatus;

    @Valid
    private List<ServiceRequest> services;
}