package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.dto.store.StoreView;
import com.smartrentcar.service.StoreQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {
    private final StoreQueryService storeQueryService;

    @GetMapping
    public ApiResponse<List<StoreView>> list(@RequestParam(required = false) String city) {
        return ApiResponse.ok(storeQueryService.list(city));
    }

    @GetMapping("/{id}")
    public ApiResponse<StoreView> detail(@PathVariable Long id) {
        return ApiResponse.ok(storeQueryService.detail(id));
    }
}

