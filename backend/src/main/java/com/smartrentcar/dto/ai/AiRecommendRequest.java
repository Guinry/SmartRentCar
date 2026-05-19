package com.smartrentcar.dto.ai;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AiRecommendRequest {
    private BigDecimal budget;
    private Integer passengers;
    private String city;
    private String scene;
    private String preference;
}

