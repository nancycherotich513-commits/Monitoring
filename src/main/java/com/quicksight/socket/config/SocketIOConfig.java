package com.quicksight.socket.config;

import com.quicksight.socket.server.SocketIOServerProvider;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SocketIOConfig {

    private final SocketIOServerProvider serverProvider;

    @PostConstruct
    public void init() {
        log.info("Starting Socket.IO server...");
        serverProvider.startServer();
    }
}
