package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.domain.entity.ServiceRequest;
import com.smartrentcar.dto.service.ServiceRequestCreateRequest;
import com.smartrentcar.security.SecurityUtils;
import com.smartrentcar.service.ServiceRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/service-requests")
@RequiredArgsConstructor
public class ServiceRequestController {
    private final ServiceRequestService serviceRequestService;

    @PostMapping
    public ApiResponse<ServiceRequest> create(@Valid @RequestBody ServiceRequestCreateRequest request) {
        return ApiResponse.ok(serviceRequestService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/my")
    public ApiResponse<List<ServiceRequest>> myRequests() {
        return ApiResponse.ok(serviceRequestService.myRequests(SecurityUtils.currentUserId()));
    }
}

