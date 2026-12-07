package com.example.ecommerce.controller;

import com.example.ecommerce.common.Result;
import com.example.ecommerce.dto.CustomerActivity;
import com.example.ecommerce.dto.CustomerSummary;
import com.example.ecommerce.dto.SalesOrderView;
import com.example.ecommerce.dto.SalesStatsResponse;
import com.example.ecommerce.repository.service.SalesService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @GetMapping("/stats")
    public Result<SalesStatsResponse> stats() {
        return Result.success(salesService.getStats());
    }

    @GetMapping("/orders")
    public Result<List<SalesOrderView>> orders() {
        return Result.success(salesService.getOrders());
    }

    @PutMapping("/orders/{id}/status")
    public Result<String> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        salesService.updateOrderStatus(id, body.get("status"));
        return Result.success("订单状态已更新");
    }

    @GetMapping("/customers")
    public Result<List<CustomerSummary>> customers() {
        return Result.success(salesService.getCustomers());
    }

    @GetMapping("/customers/{id}")
    public Result<CustomerActivity> customer(@PathVariable Long id) {
        return Result.success(salesService.getCustomerActivity(id));
    }

    @PutMapping("/customers/{id}/status")
    public Result<String> updateCustomerStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        salesService.setCustomerEnabled(id, Boolean.TRUE.equals(body.get("enabled")));
        return Result.success("客户状态已更新");
    }
}
