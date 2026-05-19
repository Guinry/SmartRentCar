package com.smartrentcar.dto.order;

import com.smartrentcar.domain.entity.Car;
import com.smartrentcar.domain.entity.RentOrder;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderView {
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
    private String carName;
    private String carImageUrl;

    public static OrderView from(RentOrder order, Car car) {
        OrderView view = new OrderView();
        BeanUtils.copyProperties(order, view);
        if (car != null) {
            view.setCarName(car.getBrand() + " " + car.getModel());
            view.setCarImageUrl(car.getImageUrl());
        }
        return view;
    }
}
