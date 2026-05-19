package com.smartrentcar.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserStatusRequest {
    @NotBlank
    private String status;
}

