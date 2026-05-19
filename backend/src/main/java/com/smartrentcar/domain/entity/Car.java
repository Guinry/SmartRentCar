package com.smartrentcar.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Car {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Long storeId;
    private String city;
    private String brand;
    private String model;
    private String plateNo;
    private String carType;
    private String energyType;
    private Integer seats;
    private BigDecimal dailyPrice;
    private BigDecimal deposit;
    private String tags;
    private String imageUrl;
    private String description;
    private String status;
    private String auditStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

