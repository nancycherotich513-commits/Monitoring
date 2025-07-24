package com.quicksight;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@OpenAPIDefinition(
        info = @Info(
                title = "QuickSight API",
                version = "1.0",
                description = "API for monitoring IT projects and their services (port & ping checks), with email notifications."))
public class QuickSightApplication {

    private static final Logger log = LoggerFactory.getLogger(QuickSightApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(QuickSightApplication.class, args);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            log.info("Application shutdown detected, releasing resources...");

        }));

    }

}
