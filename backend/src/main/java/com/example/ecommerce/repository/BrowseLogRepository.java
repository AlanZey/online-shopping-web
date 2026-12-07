package com.example.ecommerce.repository;

import com.example.ecommerce.entity.BrowseLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BrowseLogRepository extends JpaRepository<BrowseLog, Long> {
    List<BrowseLog> findTop100ByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserId(Long userId);
    List<BrowseLog> findAllByOrderByCreatedAtDesc();
}
