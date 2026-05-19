package com.smartrentcar.controller;

import com.smartrentcar.common.ApiResponse;
import com.smartrentcar.domain.entity.Review;
import com.smartrentcar.dto.review.ReviewRequest;
import com.smartrentcar.security.SecurityUtils;
import com.smartrentcar.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping
    public ApiResponse<Review> create(@Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok(reviewService.create(SecurityUtils.currentUserId(), request));
    }
}

