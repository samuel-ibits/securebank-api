package com.securebank.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(boolean success, String message, List<T> data, Pagination pagination) {
    public static <T> PageResponse<T> from(String message, Page<T> page) {
        return new PageResponse<>(
                true,
                message,
                page.getContent(),
                new Pagination(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages())
        );
    }

    public record Pagination(int page, int size, long totalElements, int totalPages) {
    }
}
