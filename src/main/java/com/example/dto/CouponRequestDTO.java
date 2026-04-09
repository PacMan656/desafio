package com.example.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponRequestDTO(

        @NotBlank(message = "Code is required")
        String code,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Discount value is required")
        @DecimalMin(value = "0.5", inclusive = true, message = "Discount value must be at least 0.5")
        BigDecimal discountValue,

        @NotNull(message = "Expiration date is required")
        LocalDate expirationDate,

        Boolean published
) {
}