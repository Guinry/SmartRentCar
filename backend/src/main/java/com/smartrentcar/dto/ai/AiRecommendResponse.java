package com.smartrentcar.dto.ai;

import java.util.List;

public record AiRecommendResponse(String mode, String summary, List<AiRecommendation> recommendations) {
}

