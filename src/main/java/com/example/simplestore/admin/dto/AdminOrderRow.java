package com.example.simplestore.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.simplestore.order.OrderStatus;

public record AdminOrderRow(
        Long id,
        String customerLabel,
        Instant orderDate,
        int itemCount,
        BigDecimal totalAmount,
        OrderStatus status,
        String shippingAddress) {
}
