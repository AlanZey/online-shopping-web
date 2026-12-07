package com.example.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailySales(LocalDate date, long orderCount, BigDecimal revenue) {
}
