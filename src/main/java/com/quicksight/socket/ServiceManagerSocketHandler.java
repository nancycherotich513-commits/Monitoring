package com.quicksight.socket;


import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import com.corundumstudio.socketio.annotation.OnEvent;
import com.quicksight.Project.Repository.ProjectRepository;
import com.quicksight.Project.entity.Project;
import com.quicksight.Service.Repository.ServiceRepository;
import com.quicksight.Service.entity.ServiceEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ServiceManagerSocketHandler {
    private final SocketIOServer socketIOServer;
    private final ServiceRepository serviceRepository;
    private final ProjectRepository projectRepository;


    @OnConnect
    public void onConnect(SocketIOClient client){
        log.info("Client {} connected",client.getSessionId());
        client.sendEvent("message", "Welcome to the Service Manager Dashboard!");

        sendAllServiceStatusesToClient(client);
        sendAllProjectStatusesToClient(client);
    }

    @OnDisconnect
    public void onDisconnect(SocketIOClient client){
        log.info("Client disconnected: {}",client.getSessionId());
    }

    @OnEvent("getProjectStatuses")
    public void onGetProjectStatuses(SocketIOClient client){
        log.info("Client {} requested project statuses",client.getSessionId());
        sendAllProjectStatusesToClient(client);
    }

    @OnEvent("getServiceStatuses")
    public  void onGetServiceStatuses(SocketIOClient client){
        log.info("Received request for service statuses from: " + client.getSessionId());
        sendAllServiceStatusesToClient(client);
    }

    private void sendAllProjectStatusesToClient(SocketIOClient client) {
        List<Project> allProjects = projectRepository.findAll();
        for (Project project : allProjects) {
            client.sendEvent("projectStatusUpdate", project.getProjectName(), project.getProjectStatus());
        }
        log.debug("Sending project status update to client {}", client.getSessionId());
    }

    private void sendAllServiceStatusesToClient(SocketIOClient client) {
        List<ServiceEntity> allServices = serviceRepository.findAll();
        for (ServiceEntity service : allServices) {
            client.sendEvent("serviceStatusUpdate", service.getServiceName(),
                    service.getStatus(),
                    (service.getLastLatency() != null ? service.getLastLatency() : -1) + "ms");
        }
        log.debug("Sent initial service statuses to client: {}", client.getSessionId());

    }

    public void sendServiceStatusUpdate(String serviceName, String status, String pingTime) {
        socketIOServer.getBroadcastOperations().sendEvent("serviceStatusUpdate", serviceName, status, pingTime);
        log.debug("Broadcasting service update: {} - {} (Ping: {})", serviceName, status, pingTime);
    }
    public void sendProjectStatusUpdate( String projectName, String status) {
        socketIOServer.getBroadcastOperations().sendEvent("projectStatusUpdate", projectName, status);
        log.debug("Broadcasting project update: {} - {}", projectName, status);
    }

}
