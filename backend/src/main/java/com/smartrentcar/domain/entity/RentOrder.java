package com.smartrentcar.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class RentOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long merchantId;
    private Long carId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer days;
    private BigDecimal totalAmount;
    private BigDecimal deposit;
    private String serviceType;
    private Long couponId;
    private BigDecimal discountAmount;
    private Long pickupStoreId;
    private Long returnStoreId;
    private String protectionPlan;
    private String status;
    private String pickupCity;
    private String pickupAddress;
    private String returnAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
