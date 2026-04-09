package com.example.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponRequestDTO(
        @NotBlank
        String code,

        @NotBlank
        String description,

        @NotNull
        @DecimalMin(value = "0.5", message = "")
        BigDecimal discountValue,

        @NotNull
        @FutureOrPresent(message = "")
        LocalDate expirationDate,

        Boolean published
){}
