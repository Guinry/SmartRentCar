package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.dto.order.OrderCreateRequest;
import com.smartrentcar.dto.order.OrderView;
import com.smartrentcar.dto.order.RefundRequest;
import com.smartrentcar.security.SecurityUtils;
import com.smartrentcar.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ApiResponse<OrderView> create(@Valid @RequestBody OrderCreateRequest request) {
        return ApiResponse.ok(orderService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    public ApiResponse<List<OrderView>> myOrders() {
        return ApiResponse.ok(orderService.userOrders(SecurityUtils.currentUserId()));
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<OrderView> pay(@PathVariable Long id) {
        return ApiResponse.ok(orderService.pay(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderView> cancel(@PathVariable Long id) {
        return ApiResponse.ok(orderService.cancel(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/refund")
    public ApiResponse<OrderView> refund(@PathVariable Long id, @RequestBody RefundRequest request) {
        return ApiResponse.ok(orderService.refund(SecurityUtils.currentUserId(), id, request));
    }
}

