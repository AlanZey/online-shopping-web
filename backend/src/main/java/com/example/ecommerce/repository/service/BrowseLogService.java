package com.example.ecommerce.repository.service;

import com.example.ecommerce.entity.BrowseLog;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.BrowseLogRepository;
import org.springframework.stereotype.Service;

@Service
public class BrowseLogService {
    private final BrowseLogRepository browseLogRepository;

    public BrowseLogService(BrowseLogRepository browseLogRepository) {
        this.browseLogRepository = browseLogRepository;
    }

    public void recordView(Long userId, Product product) {
        if (userId == null || product == null) return;
        BrowseLog log = new BrowseLog();
        log.setUserId(userId);
        log.setProductId(product.getId());
        log.setProductName(product.getName());
        log.setAction("VIEW");
        browseLogRepository.save(log);
    }
}
