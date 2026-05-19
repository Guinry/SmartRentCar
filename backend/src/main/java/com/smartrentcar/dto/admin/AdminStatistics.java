package com.smartrentcar.dto.admin;

import java.math.BigDecimal;

public record AdminStatistics(
        long userCount,
        long merchantCount,
        long carCount,
        long orderCount,
        BigDecimal paidAmount
) {
}

