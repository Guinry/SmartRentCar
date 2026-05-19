package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.dto.ai.AiChatRequest;
import com.smartrentcar.dto.ai.AiChatResponse;
import com.smartrentcar.dto.ai.AiRecommendRequest;
import com.smartrentcar.dto.ai.AiRecommendResponse;
import com.smartrentcar.security.SecurityUtils;
import com.smartrentcar.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {
    private final AiService aiService;

    @PostMapping("/recommend")
    public ApiResponse<AiRecommendResponse> recommend(@RequestBody AiRecommendRequest request) {
        return ApiResponse.ok(aiService.recommend(SecurityUtils.currentUserId(), request));
    }

    @PostMapping("/chat")
    public ApiResponse<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        return ApiResponse.ok(aiService.chat(SecurityUtils.currentUserId(), request.getMessage()));
    }
}

