package com.example.simplestore.admin.dto;

public record AdminCustomerRow(
        Long id,
        String fullName,
        String email,
        String phoneNumber,
        boolean enabled,
        boolean accountLocked,
        long orderCount) {
}
