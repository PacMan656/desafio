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
        // O teste shouldSanitizeCodeAndKeepSixCharacters verifica se o método de criação de cupom sanitiza corretamente o código fornecido, removendo caracteres não alfanuméricos e convertendo para maiúsculas, e garantindo que o código resultante tenha exatamente 6 caracteres. Ele cria um cupom com um código que contém caracteres especiais e letras minúsculas ("ab-12@34") e espera que o código sanitizado seja "AB1234".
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
        // O teste shouldRejectCodeWhenSanitizedSizeIsNotSix verifica se o método de criação de cupom rejeita corretamente um código que, após a sanitização, não possui exatamente 6 caracteres alfanuméricos. Ele tenta criar um cupom com um código que contém caracteres especiais e letras minúsculas ("abc@12") e espera que uma BusinessException seja lançada com a mensagem "Coupon code must contain exactly 6 alphanumeric characters".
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
        // O teste shouldRejectDiscountBelowMinimum verifica se o método de criação de cupom rejeita corretamente um valor de desconto abaixo do mínimo permitido (0.5). Ele tenta criar um cupom com um valor de desconto de 0.49 e espera que uma BusinessException seja lançada com a mensagem "Discount value must be at least 0.5".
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
        // O teste shouldRejectExpirationInPast verifica se o método de criação de cupom rejeita corretamente uma data de expiração que já passou. Ele tenta criar um cupom com uma data de expiração anterior à data atual do relógio fixo (2026-04-09T12:00:00Z) e espera que uma BusinessException seja lançada com a mensagem "Expiration date cannot be in the past".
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
        // O teste shouldSoftDeleteCouponAndExposeDeletedStatus verifica se o método de exclusão de cupom marca corretamente o cupom como excluído e se o método getStatus retorna o status DELETED para um cupom que foi excluído. Ele cria um cupom válido, chama o método delete() para marcá-lo como excluído e depois verifica se o método isDeleted() retorna true e se getStatus() retorna CouponStatus.DELETED.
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
        // O teste shouldNotDeleteAlreadyDeletedCoupon verifica se o método de exclusão de cupom lança uma BusinessException com a mensagem "Coupon already deleted" quando tenta excluir um cupom que já foi marcado como excluído. Ele cria um cupom válido, chama o método delete() para marcá-lo como excluído e depois tenta chamar delete() novamente, esperando que uma BusinessException seja lançada.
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
        // O teste shouldReturnActiveWhenNotDeletedAndNotExpired verifica se o método getStatus retorna o status ACTIVE para um cupom que não está marcado como excluído e cuja data de expiração ainda não passou em relação ao relógio fornecido. Ele cria um cupom com uma data de expiração futura em relação ao relógio fixo e depois verifica se getStatus() retorna CouponStatus.ACTIVE.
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
        // O teste shouldReturnInactiveWhenExpiredForCurrentClock verifica se o método getStatus retorna o status INACTIVE para um cupom que não está marcado como excluído, mas cuja data de expiração já passou em relação ao relógio fornecido. Ele cria um cupom com uma data de expiração passada em relação ao relógio fixo e depois verifica se getStatus() retorna CouponStatus.INACTIVE.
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
        // O teste shouldTrimDescriptionAndDefaultPublishedFalseWhenNull verifica se o método de criação de cupom remove os espaços em branco no início e no final da descrição e se define o campo published como false quando o valor fornecido é null. Ele cria um cupom com uma descrição contendo espaços em branco e um valor null para published, e depois verifica se a descrição foi corretamente trimada e se o campo published foi definido como false.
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
        // O teste shouldRejectBlankDescription verifica se o método de criação de cupom rejeita corretamente uma descrição que é composta apenas por espaços em branco. Ele tenta criar um cupom com uma descrição que contém apenas espaços e espera que uma BusinessException seja lançada com a mensagem "Description is required".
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
        // O teste shouldRejectNullCode verifica se o método de criação de cupom rejeita corretamente um código nulo. Ele tenta criar um cupom com um valor null para o código e espera que uma BusinessException seja lançada com a mensagem "Code is required".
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
