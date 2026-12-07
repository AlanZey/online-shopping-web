package com.example.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CustomerSummary(
        Long id,
        String username,
        String email,
        String phone,
        Boolean enabled,
        LocalDateTime createdAt,
        long orderCount,
        BigDecimal totalSpent,
        long browseCount
) {
}
