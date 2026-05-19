package com.smartrentcar.dto.car;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CarCreateRequest {
    private Long storeId;
    @NotBlank
    private String city;
    @NotBlank
    private String brand;
    @NotBlank
    private String model;
    @NotBlank
    private String plateNo;
    @NotBlank
    private String carType;
    @NotBlank
    private String energyType;
    @NotNull
    @Min(2)
    private Integer seats;
    @NotNull
    @DecimalMin("1.00")
    private BigDecimal dailyPrice;
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal deposit;
    private String tags;
    private String imageUrl;
    private String description;
    @Min(0)
    private Integer totalStock = 1;
}

