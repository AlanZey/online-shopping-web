package com.example.ecommerce.dto;

import com.example.ecommerce.entity.OrderItem;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SalesOrderView(
        Long id,
        Long userId,
        String username,
        String email,
        BigDecimal totalPrice,
        String status,
        LocalDateTime createdAt,
        List<OrderItem> items
) {
}
