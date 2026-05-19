package com.smartrentcar.dto.ai;

import com.smartrentcar.dto.car.CarView;

public record AiRecommendation(CarView car, int score, String reason) {
}

