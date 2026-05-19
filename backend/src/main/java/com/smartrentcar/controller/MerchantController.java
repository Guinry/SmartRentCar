package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.dto.car.CarCreateRequest;
import com.smartrentcar.dto.car.CarView;
import com.smartrentcar.dto.order.OrderView;
import com.smartrentcar.domain.entity.ServiceRequest;
import com.smartrentcar.dto.service.ServiceRequestStatusRequest;
import com.smartrentcar.security.SecurityUtils;
import com.smartrentcar.service.CarService;
import com.smartrentcar.service.OrderService;
import com.smartrentcar.service.ServiceRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {
    private final CarService carService;
    private final OrderService orderService;
    private final ServiceRequestService serviceRequestService;

    @GetMapping("/cars")
    public ApiResponse<List<CarView>> cars() {
        return ApiResponse.ok(carService.merchantCars(SecurityUtils.currentUserId()));
    }

    @PostMapping("/cars")
    public ApiResponse<CarView> createCar(@Valid @RequestBody CarCreateRequest request) {
        return ApiResponse.ok(carService.create(SecurityUtils.currentUserId(), request));
    }

    @PatchMapping("/cars/{id}/status")
    public ApiResponse<Void> updateCarStatus(@PathVariable Long id, @RequestParam String status) {
        carService.updateStatus(id, status);
        return ApiResponse.ok();
    }

    @GetMapping("/orders")
    public ApiResponse<List<OrderView>> orders() {
        return ApiResponse.ok(orderService.merchantOrders(SecurityUtils.currentUserId()));
    }

    @PatchMapping("/orders/{id}/status")
    public ApiResponse<OrderView> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        return ApiResponse.ok(orderService.merchantUpdateStatus(SecurityUtils.currentUserId(), id, status));
    }

    @GetMapping("/service-requests")
    public ApiResponse<List<ServiceRequest>> serviceRequests() {
        return ApiResponse.ok(serviceRequestService.merchantRequests(SecurityUtils.currentUserId()));
    }

    @PatchMapping("/service-requests/{id}/status")
    public ApiResponse<ServiceRequest> updateServiceRequest(@PathVariable Long id, @RequestBody ServiceRequestStatusRequest request) {
        return ApiResponse.ok(serviceRequestService.updateStatus(id, request));
    }
}
