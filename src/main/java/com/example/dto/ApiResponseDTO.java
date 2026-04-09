package com.example.dto;

import java.time.Instant;

public record ApiResponseDTO<T>(
        Instant timestamp,
        boolean success,
        T data,
        ApiErrorDTO error
) {
    public static <T> ApiResponseDTO<T> success(T data) {
        return new ApiResponseDTO<>(Instant.now(), true, data, null);
    }

    public static <T> ApiResponseDTO<T> failure(ApiErrorDTO error) {
        return new ApiResponseDTO<>(Instant.now(), false, null, error);
    }
}
