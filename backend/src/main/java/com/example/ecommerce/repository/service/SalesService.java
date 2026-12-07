package com.example.ecommerce.repository.service;

import com.example.ecommerce.dto.*;
import com.example.ecommerce.entity.*;
import com.example.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SalesService {
    private static final List<String> PAID_STATUSES = List.of("PAID", "SHIPPED", "COMPLETED");
    private static final List<String> PENDING_STATUSES = List.of("PENDING_PAYMENT", "pending");
    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "PENDING_PAYMENT", "PAID", "SHIPPED", "COMPLETED", "CANCELLED"
    );
    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "PENDING_PAYMENT", Set.of("PAID", "CANCELLED"),
            "PAID", Set.of("SHIPPED", "COMPLETED", "CANCELLED"),
            "SHIPPED", Set.of("COMPLETED"),
            "COMPLETED", Set.of(),
            "CANCELLED", Set.of()
    );

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final BrowseLogRepository browseLogRepository;

    public SalesService(
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderRepository orderRepository,
            BrowseLogRepository browseLogRepository
    ) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.browseLogRepository = browseLogRepository;
    }

    public SalesStatsResponse getStats() {
        List<Order> paidOrders = orderRepository.findByStatusIn(PAID_STATUSES);
        BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getTotalPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<LocalDate, List<Order>> groupedByDate = paidOrders.stream()
                .filter(order -> order.getCreatedAt() != null)
                .collect(Collectors.groupingBy(order -> order.getCreatedAt().toLocalDate()));

        LocalDate today = LocalDate.now();
        List<DailySales> dailySales = new ArrayList<>();
        for (int daysAgo = 6; daysAgo >= 0; daysAgo--) {
            LocalDate date = today.minusDays(daysAgo);
            List<Order> orders = groupedByDate.getOrDefault(date, List.of());
            BigDecimal revenue = orders.stream()
                    .map(Order::getTotalPrice)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dailySales.add(new DailySales(date, orders.size(), revenue));
        }

        return new SalesStatsResponse(
                productRepository.count(),
                userRepository.countByRole(Role.CUSTOMER),
                orderRepository.count(),
                paidOrders.size(),
                orderRepository.countByStatusIn(PENDING_STATUSES),
                totalRevenue,
                dailySales
        );
    }

    public List<SalesOrderView> getOrders() {
        Map<Long, User> users = userRepository.findAll().stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(order -> toView(order, users.get(order.getUserId())))
                .toList();
    }

    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new RuntimeException("不支持的订单状态");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        String currentStatus = "pending".equals(order.getStatus())
                ? "PENDING_PAYMENT"
                : order.getStatus();
        if (!Objects.equals(currentStatus, normalized)
                && !ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(normalized)) {
            throw new RuntimeException("不允许从 " + currentStatus + " 变更为 " + normalized);
        }

        if ("CANCELLED".equals(normalized) && !"CANCELLED".equals(currentStatus)) {
            List<OrderItem> items = order.getItems() == null ? List.of() : order.getItems();
            for (OrderItem item : items) {
                productRepository.restoreStock(item.getProductId(), item.getQuantity());
            }
        }
        order.setStatus(normalized);
        orderRepository.save(order);
    }

    public List<CustomerSummary> getCustomers() {
        return userRepository.findByRoleOrderByCreatedAtDesc(Role.CUSTOMER).stream()
                .map(this::toCustomerSummary)
                .toList();
    }

    public CustomerActivity getCustomerActivity(Long customerId) {
        User user = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("客户不存在"));
        if (user.getRole() != Role.CUSTOMER) throw new RuntimeException("该用户不是顾客");

        List<SalesOrderView> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(customerId).stream()
                .map(order -> toView(order, user))
                .toList();
        List<BrowseLog> browseLogs = browseLogRepository.findTop100ByUserIdOrderByCreatedAtDesc(customerId);
        return new CustomerActivity(toCustomerSummary(user), orders, browseLogs);
    }

    public void setCustomerEnabled(Long customerId, boolean enabled) {
        User user = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("客户不存在"));
        if (user.getRole() != Role.CUSTOMER) throw new RuntimeException("该用户不是顾客");
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    private CustomerSummary toCustomerSummary(User user) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        BigDecimal totalSpent = orders.stream()
                .filter(order -> PAID_STATUSES.contains(order.getStatus()))
                .map(Order::getTotalPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CustomerSummary(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                !Boolean.FALSE.equals(user.getEnabled()),
                user.getCreatedAt(),
                orders.size(),
                totalSpent,
                browseLogRepository.countByUserId(user.getId())
        );
    }

    private SalesOrderView toView(Order order, User user) {
        return new SalesOrderView(
                order.getId(),
                order.getUserId(),
                user == null ? "已删除用户" : user.getUsername(),
                user == null ? null : user.getEmail(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getItems()
        );
    }
}
