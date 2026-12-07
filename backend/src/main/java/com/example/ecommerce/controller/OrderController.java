package com.example.ecommerce.controller;
import com.example.ecommerce.common.Result;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.repository.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired private OrderService orderService;

    @PostMapping
    public Result<Long> create(HttpServletRequest request) {
        return Result.success(orderService.createOrder((Long) request.getAttribute("userId")));
    }

    @GetMapping
    public Result<List<Order>> list(HttpServletRequest request) {
        return Result.success(orderService.getUserOrders((Long) request.getAttribute("userId")));
    }

    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id, HttpServletRequest request) {
        return Result.success(orderService.getUserOrder((Long) request.getAttribute("userId"), id));
    }

    @PostMapping("/{id}/pay")
    public Result<String> pay(@PathVariable Long id, HttpServletRequest request) {
        boolean emailSent = orderService.payOrder((Long) request.getAttribute("userId"), id);
        return Result.success(emailSent
                ? "付款成功，订单确认邮件已发送"
                : "付款成功，但邮件未发送，请检查邮箱或 SMTP 配置");
    }
}
