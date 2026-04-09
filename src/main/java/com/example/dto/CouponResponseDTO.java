package com.example.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CouponResponseDTO(
    UUID id,
    String code,
    String description,
    BigDecimal discountValue,
    Instant expirationDate,
    String status,
    boolean published,
    boolean redeemed

){}