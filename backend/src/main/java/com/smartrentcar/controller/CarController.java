package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.dto.car.CarQuery;
import com.smartrentcar.dto.car.CarView;
import com.smartrentcar.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {
    private final CarService carService;

    @GetMapping
    public ApiResponse<List<CarView>> list(CarQuery query) {
        return ApiResponse.ok(carService.list(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<CarView> detail(@PathVariable Long id) {
        return ApiResponse.ok(carService.detail(id));
    }
}

