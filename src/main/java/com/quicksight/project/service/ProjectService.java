package com.quicksight.project.service;

import com.quicksight.project.repository.ProjectRepository;
import com.quicksight.project.dto.ProjectRequest;
import com.quicksight.project.dto.ProjectResponse;
import com.quicksight.project.entity.Project;
import com.quicksight.services.dto.ServiceResponse;
import com.quicksight.services.entity.ServiceEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;


import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponse createProject(ProjectRequest projectRequest) {
        Project project = Project.builder()
                .projectName(projectRequest.getProjectName())
                .description(projectRequest.getDescription())
                .ipAddress(projectRequest.getIpAddress())
                .projectStatus("UNKNOWN")
                .build();

        if (projectRequest.getServices() != null) {
            projectRequest.getServices().forEach(serviceRequest -> {

                String serviceHost = serviceRequest.getHost();
                boolean userProjectIp = Boolean.TRUE.equals(serviceRequest.getUseProjectIp());

                if (userProjectIp || serviceHost == null || serviceHost.isEmpty()) {
                    serviceHost = project.getIpAddress();
                    userProjectIp = true;
                }
                ServiceEntity service = ServiceEntity.builder()
                        .serviceName(serviceRequest.getServiceName())
                        .host(serviceHost)
                        .port(serviceRequest.getPort())
                        .useProjectIp(userProjectIp)
                        .consecutiveFailures(0)
                        .consecutiveTimeouts(0)
                        .consecutiveHighLatencyCount(0)
                        .status("UNKNOWN")
                        .build();
                project.addService(service);
            });
        }

        Project savedProject = projectRepository.save(project);
        return mapToProjectResponse(savedProject);
    }


    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAllByDeletedFalse().stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectRepository.findByIdAndDeletedFalse(projectId)
                .map(this::mapToProjectResponse)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));
    }


    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectRequest projectRequest) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        project.setProjectName(projectRequest.getProjectName());
        project.setIpAddress(projectRequest.getIpAddress());
        project.setDescription(projectRequest.getDescription());

        Project updatedProject = projectRepository.save(project);
        return mapToProjectResponse(updatedProject);
    }

    @Transactional
    public void deleteProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project with ID " + projectId + " not found"));

        // Mark as deleted instead of physically removing
        project.setDeleted(true);
        project.setDeletedAt(LocalDateTime.now());

        // Save the updated entity
        projectRepository.save(project);
    }

    public ProjectResponse mapToProjectResponse(Project project) {
        List<ServiceResponse> serviceResponses = project.getServices().stream().map(service ->
                ServiceResponse.builder()
                        .id(service.getId())
                        .serviceName(service.getServiceName())
                        .host(service.getHost())
                        .port(service.getPort())
                        .status(service.getStatus())
                        .consecutiveFailures(0)
                        .build()
        ).toList();

        return ProjectResponse.builder()
                .id(project.getId())
                .projectName(project.getProjectName())
                .description(project.getDescription())
                .ipAddress(project.getIpAddress())
                .projectStatus(project.getProjectStatus())
                .services(serviceResponses)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

}