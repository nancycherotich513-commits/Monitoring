package com.quicksight.socket.server;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;
import jakarta.annotation.PreDestroy;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SocketIOServerProvider {

    @Value("${socket.server.host}")
    private String socketHost;

    @Value("${socket.server.port}")
    private int socketPort;

    @Getter
    private SocketIOServer server;

    public void startServer() {
        Configuration config = new Configuration();
        config.setHostname(socketHost);
        config.setPort(socketPort);
        config.setOrigin("http://localhost:3002");

        this.server = new SocketIOServer(config);
        this.server.start();
    }

    @PreDestroy
    public void stop() {
        if (server != null) {
            server.stop();
        }
    }
}
