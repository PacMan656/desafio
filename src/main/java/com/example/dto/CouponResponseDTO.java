package com.example.dto;

import com.example.domain.Coupon;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CoupomResponseDTO (
    UUID id,
    String code,
    String description,
    BigDecimal discountValue,
    LocalDate expirateDate,
    boolean published,
    boolean redeemed

){}