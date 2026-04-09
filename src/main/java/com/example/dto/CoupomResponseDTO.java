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

){
    public static CoupomResponseDTO fromEntity(Coupon coupon){
        return new CoupomResponseDTO(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountValue(),
                coupon.getExpirationDate(),
                coupon.isPublished(),
                coupon.isRedeemed()
        );
    }
}