package com.example.ecommerce.dto;

import com.example.ecommerce.entity.BrowseLog;
import java.util.List;

public record CustomerActivity(
        CustomerSummary customer,
        List<SalesOrderView> orders,
        List<BrowseLog> browseLogs
) {
}
