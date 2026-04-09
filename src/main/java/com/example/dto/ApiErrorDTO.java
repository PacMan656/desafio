package com.example.dto;

import java.util.Map;

public record ApiErrorDTO(
        String code,
        String message,
        Map<String, String> details
) {
}
