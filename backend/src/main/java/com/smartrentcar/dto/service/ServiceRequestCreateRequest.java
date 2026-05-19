package com.smartrentcar.dto.service;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ServiceRequestCreateRequest {
    @NotBlank
    private String serviceType;
    @NotBlank
    private String name;
    @NotBlank
    private String phone;
    private String city;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer passengers;
    private BigDecimal budget;
    private String companyName;
    private String routeFrom;
    private String routeTo;
    private String requirements;
}

