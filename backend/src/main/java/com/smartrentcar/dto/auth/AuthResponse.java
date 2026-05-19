package com.smartrentcar.dto.auth;

import com.smartrentcar.domain.entity.User;

public record AuthResponse(String token, User user) {
}

