package com.quicksight.config;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;
import jakarta.annotation.PreDestroy;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;


@Component
@Log4j2
public class SocketIOConfig {
    @Value("${socket.server.host}")
    private String socketHost;
    @Value("${socket.server.port}")
    private int socketPort;

    private SocketIOServer server;

    @Bean
    public SocketIOServer socketIOServer(){

        Configuration configuration = new Configuration();
        configuration.setHostname(socketHost);
        configuration.setPort(socketPort);
        configuration.setOrigin("http://localhost:3002");



        server = new SocketIOServer(configuration);
        server.start();
//        server.addConnectListener(socketIOClient -> log.info("User {} connected",socketIOClient.getSessionId()));
//        server.addDisconnectListener(socketIOClient -> socketIOClient.getNamespace().getAllClients().forEach(data -> {
//            log.info("User {} disconnected",data.getSessionId().toString());
//        }));
        return server;
    }

    @PreDestroy
    public void stopSocketIOServer(){
        if (server != null){
            server.stop();
        }
    }
}