package com.smartrentcar.dto.service;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ServiceRequestStatusRequest {
    @NotBlank
    private String status;
    private String remark;
}

