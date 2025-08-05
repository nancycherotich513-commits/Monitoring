package com.quicksight.socket.broadcaster;

import com.corundumstudio.socketio.SocketIOServer;
import com.quicksight.alerts.dto.AlertResponse;
import com.quicksight.alerts.entity.Alert;
import com.quicksight.alerts.util.AlertMapper;
import com.quicksight.socket.server.SocketIOServerProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocketBroadcaster implements Broadcaster {

    private final SocketIOServerProvider provider;
    private final AlertMapper alertMapper;

    private SocketIOServer getServer() {
        return provider.getServer();
    }

    public void broadcastAlertUpdate(Alert alert, List<AlertResponse> recentAlerts) {
        AlertResponse response = alertMapper.toAlertResponse(alert);
        getServer().getBroadcastOperations().sendEvent("alertUpdate", response);
        getServer().getBroadcastOperations().sendEvent("recentAlerts", recentAlerts);
    }


    @Override
    public void broadcastServiceStatus(String name, String status, String latency) {
        getServer().getBroadcastOperations().sendEvent("serviceStatusUpdate", name, status, latency);
        log.debug("Broadcasted service status: {} = {}, {}ms", name, status, latency);
    }

    @Override
    public void broadcastProjectStatus(String name, String status) {
        getServer().getBroadcastOperations().sendEvent("projectStatusUpdate", name, status);
        log.debug("Broadcasted project status: {} = {}", name, status);
    }
}
