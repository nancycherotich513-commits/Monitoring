package com.quicksight.socket.handler;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import com.corundumstudio.socketio.annotation.OnEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.quicksight.project.repository.ProjectRepository;
import com.quicksight.project.entity.Project;
import com.quicksight.services.repository.ServiceRepository;
import com.quicksight.services.entity.ServiceEntity;
import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.service.interfaces.AlertService;
import com.quicksight.socket.events.SocketEvents;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DashboardSocketHandler {

    private final ServiceRepository serviceRepository;
    private final ProjectRepository projectRepository;
    private final AlertService alertService;

    @OnConnect
    public void onConnect(SocketIOClient client) {
        log.info("Client {} connected", client.getSessionId());
        client.sendEvent("message", "Welcome to Quicksight Dashboard!");
        sendInitialData(client);
    }

    @OnDisconnect
    public void onDisconnect(SocketIOClient client) {
        log.info("Client {} disconnected", client.getSessionId());
    }

    @OnEvent(SocketEvents.PROJECT_STATUS_UPDATE)
    public void handleProjectStatusRequest(SocketIOClient client) {
        log.info("Client {} requested project statuses", client.getSessionId());
        sendProjectStatuses(client);
    }

    @OnEvent(SocketEvents.SERVICE_STATUS_UPDATE)
    public void handleServiceStatusRequest(SocketIOClient client) {
        log.info("Client {} requested service statuses", client.getSessionId());
        sendServiceStatuses(client);
    }

    @OnEvent(SocketEvents.GET_RECENT_ALERTS)
    public void handleRecentAlertsRequest(SocketIOClient client, JsonNode data) {
        Long projectId = data.has("projectId") ? data.get("projectId").asLong() : null;
        log.info("Client {} requested recent alerts for project ID: {}", client.getSessionId(), projectId);
        sendRecentAlerts(client, projectId);
    }

    private void sendInitialData(SocketIOClient client) {
        sendServiceStatuses(client);
        sendProjectStatuses(client);
        sendRecentAlerts(client, null);
    }

    private void sendServiceStatuses(SocketIOClient client) {
        List<ServiceEntity> services = serviceRepository.findAll();
        services.forEach(service -> client.sendEvent(
                "serviceStatusUpdate",
                service.getServiceName(),
                service.getStatus(),
                (service.getLastLatency() != null ? service.getLastLatency() : -1) + "ms"
        ));
    }

    private void sendProjectStatuses(SocketIOClient client) {
        List<Project> projects = projectRepository.findAll();
        projects.forEach(project -> client.sendEvent(
                "projectStatusUpdate",
                project.getProjectName(),
                project.getProjectStatus()
        ));
    }

    private void sendRecentAlerts(SocketIOClient client, Long projectId) {
        List<AlertResponse> recentAlerts = alertService.getRecentAlerts(projectId);
        client.sendEvent("recentAlerts", recentAlerts);
    }
}
