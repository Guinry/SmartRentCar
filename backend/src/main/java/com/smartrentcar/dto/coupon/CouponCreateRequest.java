package com.smartrentcar.dto.coupon;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponCreateRequest {
    @NotBlank
    private String title;
    private String description;
    private String type = "ORDER_DISCOUNT";
    @DecimalMin("0.01")
    private BigDecimal discountAmount;
    @DecimalMin("0.00")
    private BigDecimal thresholdAmount;
    @Min(1)
    private Integer totalQuantity;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
}

