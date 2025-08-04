package com.quicksight.services.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequest {
    @NotBlank(message = "Service name is required")
    private String serviceName;

    private String host;

    private String status;



    @NotNull(message = "Port is required")
    private Integer port;

    private Boolean useProjectIp = false;




}