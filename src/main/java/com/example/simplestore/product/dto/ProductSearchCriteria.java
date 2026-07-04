package com.example.simplestore.product.dto;

import java.util.List;

import org.springframework.data.domain.Sort;

public record ProductSearchCriteria(
        String search,
        Long categoryId,
        int page,
        int size,
        String sort,
        Sort.Direction direction) {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;
    private static final List<String> ALLOWED_SORTS = List.of("name", "price", "stock", "createdAt", "updatedAt");

    public static ProductSearchCriteria of(
            String search,
            Long categoryId,
            int page,
            int size,
            String sort,
            String direction) {
        int safePage = Math.max(page, DEFAULT_PAGE);
        int safeSize = Math.min(Math.max(size, 1), MAX_SIZE);
        String safeSort = ALLOWED_SORTS.contains(sort) ? sort : "name";
        Sort.Direction safeDirection = parseDirection(direction);
        return new ProductSearchCriteria(search, categoryId, safePage, safeSize, safeSort, safeDirection);
    }

    public static List<String> allowedSorts() {
        return ALLOWED_SORTS;
    }

    private static Sort.Direction parseDirection(String direction) {
        if (direction == null) {
            return Sort.Direction.ASC;
        }

        try {
            return Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            return Sort.Direction.ASC;
        }
    }
}
