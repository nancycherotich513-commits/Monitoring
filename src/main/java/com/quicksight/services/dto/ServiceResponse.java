package com.quicksight.services.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponse {

    private Long id;
    private String serviceName;
    private String host;
    private int port;
    private String status;
    private String lastNotifiedStatus;
    private Integer consecutiveFailures;
    private LocalDateTime lastChecked;
    private String details;
    private Integer latency;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean useProjectIp;


}