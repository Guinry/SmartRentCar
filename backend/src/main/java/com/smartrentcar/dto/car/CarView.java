package com.smartrentcar.dto.car;

import com.smartrentcar.domain.entity.Car;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;

@Data
public class CarView {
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
    private Integer availableStock;
    private Double rating;

    public static CarView from(Car car) {
        CarView view = new CarView();
        BeanUtils.copyProperties(car, view);
        return view;
    }
}

