package com.example.service;

import com.example.domain.Coupon;
import com.example.dto.CouponRequestDTO;
import com.example.dto.CouponResponseDTO;
import com.example.exception.BusinessException;
import com.example.repository.CouponRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class CouponService {

    private final CouponRepository repository;
    private final Clock clock;

    public CouponService(CouponRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public CouponResponseDTO create(CouponRequestDTO request) {
        Instant expirationInstant = request.expirationDate()
                .atTime(LocalTime.MAX)
                .toInstant(ZoneOffset.UTC);

        Coupon coupon = Coupon.create(
                request.code(),
                request.description(),
                request.discountValue(),
                expirationInstant,
                request.published(),
                clock
        );

        if (repository.existsByCode(coupon.getCode())) {
            throw new BusinessException("Coupon code already exists");
        }

        Coupon saved = repository.save(coupon);
        return toResponse(saved);
    }

    public CouponResponseDTO findById(UUID id) {
        Coupon coupon = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Coupon not found"));

        return toResponse(coupon);
    }

    @Transactional
    public void delete(UUID id) {
        Coupon coupon = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Coupon not found"));

        coupon.delete();
        repository.save(coupon);
    }

    private CouponResponseDTO toResponse(Coupon coupon) {
        return new CouponResponseDTO(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountValue(),
                coupon.getExpirationDate(),
                coupon.getStatus(clock).name(),
                coupon.isPublished(),
                coupon.isRedeemed()
        );
    }
}