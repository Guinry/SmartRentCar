package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.domain.entity.User;
import com.smartrentcar.dto.auth.AuthResponse;
import com.smartrentcar.dto.auth.LoginRequest;
import com.smartrentcar.dto.auth.RegisterRequest;
import com.smartrentcar.security.SecurityUtils;
import com.smartrentcar.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<User> me() {
        return ApiResponse.ok(authService.me(SecurityUtils.currentUserId()));
    }
}

