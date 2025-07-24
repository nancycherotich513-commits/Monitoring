package com.quicksight.Project.service;

import com.quicksight.Project.Repository.ProjectRepository;
import com.quicksight.Project.dto.ProjectRequest;
import com.quicksight.Project.dto.ProjectResponse;
import com.quicksight.Project.entity.Project;
import com.quicksight.Service.dto.ServiceResponse;
import com.quicksight.Service.entity.ServiceEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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
                ServiceEntity service = ServiceEntity.builder()
                        .serviceName(serviceRequest.getServiceName())
                        .host(serviceRequest.getHost())
                        .port(serviceRequest.getPort())
                        .consecutiveFailures(0)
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
        return projectRepository.findAll().stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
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
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project with ID " + projectId + " not found");
        }
        projectRepository.deleteById(projectId);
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
                .build();
    }

}