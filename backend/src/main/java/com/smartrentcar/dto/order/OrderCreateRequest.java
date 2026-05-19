package com.smartrentcar.dto.order;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderCreateRequest {
    @NotNull
    private Long carId;
    private Long couponId;
    private Long pickupStoreId;
    private Long returnStoreId;
    private String protectionPlan;
    @NotNull
    @Future
    private LocalDateTime startTime;
    @NotNull
    @Future
    private LocalDateTime endTime;
    private String pickupCity;
    private String pickupAddress;
    private String returnAddress;
}
