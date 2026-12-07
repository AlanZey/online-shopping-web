package com.example.ecommerce.dto;

import java.math.BigDecimal;
import java.util.List;

public record SalesStatsResponse(
        long productCount,
        long customerCount,
        long orderCount,
        long paidOrderCount,
        long pendingOrderCount,
        BigDecimal totalRevenue,
        List<DailySales> dailySales
) {
}
