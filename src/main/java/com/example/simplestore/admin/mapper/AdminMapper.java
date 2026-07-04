package com.example.simplestore.admin.mapper;

import org.springframework.stereotype.Component;

import com.example.simplestore.admin.dto.AdminCustomerRow;
import com.example.simplestore.admin.dto.AdminOrderRow;
import com.example.simplestore.order.Order;
import com.example.simplestore.user.User;

@Component
public class AdminMapper {

    public AdminOrderRow toOrderRow(Order order) {
        String customerLabel = order.getUser().getFullName().isBlank()
                ? order.getUser().getEmail()
                : order.getUser().getFullName();
        int itemCount = order.getItems().stream()
                .mapToInt(item -> item.getQuantity())
                .sum();

        return new AdminOrderRow(
                order.getId(),
                customerLabel,
                order.getOrderDate(),
                itemCount,
                order.getTotalAmount(),
                order.getStatus(),
                order.getShippingAddress());
    }

    public AdminCustomerRow toCustomerRow(User user, long orderCount) {
        return new AdminCustomerRow(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.isEnabled(),
                user.isAccountLocked(),
                orderCount);
    }
}
