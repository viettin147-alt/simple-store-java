package com.example.simplestore.admin.dto;

import java.math.BigDecimal;

public record AdminDashboardStats(
        long categoryCount,
        long productCount,
        long customerCount,
        long orderCount,
        long pendingOrderCount,
        long completedOrderCount,
        BigDecimal revenueTotal) {
}
