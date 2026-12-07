package com.example.ecommerce.repository;
import com.example.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findAllByOrderByCreatedAtDesc();
    long countByUserId(Long userId);
    long countByStatusIn(List<String> statuses);
    List<Order> findByStatusIn(List<String> statuses);
    List<Order> findByUserIdAndStatusIn(Long userId, List<String> statuses);
}
