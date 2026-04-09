package com.example.domain;

import com.example.domain.enums.CouponStatus;
import com.example.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CouponTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-04-09T12:00:00Z"),
            ZoneOffset.UTC
    );

    @Test
    void shouldSanitizeCodeAndKeepSixCharacters() {
        Coupon coupon = Coupon.create(
                "ab-12@34",
                "Cupom valido",
                new BigDecimal("1.00"),
                LocalDate.of(2026, 4, 10).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                true,
                FIXED_CLOCK
        );

        assertEquals("AB1234", coupon.getCode());
    }

    @Test
    void shouldRejectCodeWhenSanitizedSizeIsNotSix() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> Coupon.create(
                        "abc@12",
                        "Cupom invalido",
                        new BigDecimal("1.00"),
                        LocalDate.of(2026, 4, 10).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                        true,
                        FIXED_CLOCK
                )
        );

        assertEquals("Coupon code must contain exactly 6 alphanumeric characters", ex.getMessage());
    }

    @Test
    void shouldRejectDiscountBelowMinimum() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> Coupon.create(
                        "ABC123",
                        "Cupom invalido",
                        new BigDecimal("0.49"),
                        LocalDate.of(2026, 4, 10).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                        false,
                        FIXED_CLOCK
                )
        );

        assertEquals("Discount value must be at least 0.5", ex.getMessage());
    }

    @Test
    void shouldRejectExpirationInPast() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> Coupon.create(
                        "ABC123",
                        "Cupom invalido",
                        new BigDecimal("1.00"),
                        LocalDate.of(2026, 4, 8).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                        false,
                        FIXED_CLOCK
                )
        );

        assertEquals("Expiration date cannot be in the past", ex.getMessage());
    }

    @Test
    void shouldSoftDeleteCouponAndExposeDeletedStatus() {
        Coupon coupon = Coupon.create(
                "ABC123",
                "Cupom valido",
                new BigDecimal("1.00"),
                LocalDate.of(2026, 4, 10).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                true,
                FIXED_CLOCK
        );

        coupon.delete();

        assertTrue(coupon.isDeleted());
        assertEquals(CouponStatus.DELETED, coupon.getStatus(FIXED_CLOCK));
    }

    @Test
    void shouldNotDeleteAlreadyDeletedCoupon() {
        Coupon coupon = Coupon.create(
                "ABC123",
                "Cupom valido",
                new BigDecimal("1.00"),
                LocalDate.of(2026, 4, 10).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                true,
                FIXED_CLOCK
        );

        coupon.delete();

        BusinessException ex = assertThrows(BusinessException.class, coupon::delete);
        assertEquals("Coupon already deleted", ex.getMessage());
    }

    @Test
    void shouldReturnActiveWhenNotDeletedAndNotExpired() {
        Coupon coupon = Coupon.create(
                "ZX12Y9",
                "Cupom ativo",
                new BigDecimal("2.00"),
                LocalDate.of(2026, 4, 20).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                true,
                FIXED_CLOCK
        );

        assertEquals(CouponStatus.ACTIVE, coupon.getStatus(FIXED_CLOCK));
    }

    @Test
    void shouldReturnInactiveWhenExpiredForCurrentClock() {
        Coupon coupon = Coupon.create(
                "ZX12Y9",
                "Cupom expira",
                new BigDecimal("2.00"),
                LocalDate.of(2026, 4, 10).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                true,
                FIXED_CLOCK
        );

        Clock futureClock = Clock.fixed(Instant.parse("2026-04-11T12:00:00Z"), ZoneOffset.UTC);
        assertEquals(CouponStatus.INACTIVE, coupon.getStatus(futureClock));
    }

    @Test
    void shouldTrimDescriptionAndDefaultPublishedFalseWhenNull() {
        Coupon coupon = Coupon.create(
                "LMN789",
                "  descricao com espacos  ",
                new BigDecimal("5.00"),
                LocalDate.of(2026, 4, 12).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                null,
                FIXED_CLOCK
        );

        assertEquals("descricao com espacos", coupon.getDescription());
        assertFalse(coupon.isPublished());
    }

    @Test
    void shouldRejectBlankDescription() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> Coupon.create(
                        "QWE123",
                        "   ",
                        new BigDecimal("1.00"),
                        LocalDate.of(2026, 4, 12).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                        false,
                        FIXED_CLOCK
                )
        );

        assertEquals("Description is required", ex.getMessage());
    }

    @Test
    void shouldRejectNullCode() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> Coupon.create(
                        null,
                        "Descricao",
                        new BigDecimal("1.00"),
                        LocalDate.of(2026, 4, 12).atTime(23, 59, 59).toInstant(ZoneOffset.UTC),
                        false,
                        FIXED_CLOCK
                )
        );

        assertEquals("Code is required", ex.getMessage());
    }
}
