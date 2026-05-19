package com.smartrentcar.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ServiceRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long merchantId;
    private String serviceType;
    private String name;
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
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

