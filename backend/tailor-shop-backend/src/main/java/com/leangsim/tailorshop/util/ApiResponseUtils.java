package com.leangsim.tailorshop.util;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Utility for building standard API responses.
 */
public final class ApiResponseUtils {

    private ApiResponseUtils() {
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.success(message, data);
    }

    public static <T> ApiResponse<PageResponse<T>> paged(Page<T> page, String message) {
        PageResponse<T> response = new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success(message, response);
    }

    public static <T, R> ApiResponse<PageResponse<R>> paged(Page<T> page, Function<T, R> mapper, String message) {
        PageResponse<R> response = new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success(message, response);
    }
}