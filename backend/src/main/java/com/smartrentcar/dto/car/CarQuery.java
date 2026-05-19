package com.smartrentcar.dto.car;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CarQuery {
    private String keyword;
    private String city;
    private String carType;
    private String energyType;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
}

