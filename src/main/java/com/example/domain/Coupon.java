package com.example.domain;

import com.example.domain.enums.CouponStatus;
import com.example.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "coupons")
@Where(clause = "deleted = false")
public class Coupon {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 6)
    private String code;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private Instant expirationDate;

    @Column(nullable = false)
    private boolean published;

    @Column(nullable = false)
    private boolean redeemed;

    @Column(nullable = false)
    private boolean deleted;

    protected Coupon() {
    }

    // O construtor privado é utilizado para garantir que os objetos Coupon sejam criados apenas por meio do método estático create, que encapsula toda a lógica de validação e criação do cupom. Isso ajuda a manter a integridade dos dados e a garantir que todas as regras de negócio sejam aplicadas corretamente.
    private Coupon(
            UUID id,
            String code,
            String description,
            BigDecimal discountValue,
            Instant expirationDate,
            boolean published,
            boolean redeemed,
            boolean deleted
    ) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.discountValue = discountValue;
        this.expirationDate = expirationDate;
        this.published = published;
        this.redeemed = redeemed;
        this.deleted = deleted;
    }

    // O metodo create que encapsula a lógica de criação do cupom, incluindo a sanitização do código, validação dos campos e geração do ID. Ele utiliza o Clock para validar a data de expiração em relação ao momento atual, o que facilita os testes unitários.
    public static Coupon create(
            String code,
            String description,
            BigDecimal discountValue,
            Instant expirationDate,
            Boolean published,
            Clock clock
    ) {
        // Ele chama os métodos de validação para garantir que os dados fornecidos atendam aos requisitos de negócio, como formato do código, valor do desconto e data de expiração. Se alguma validação falhar, uma BusinessException é lançada com uma mensagem apropriada.
        validateExpirationDate(expirationDate, clock);
        validateDiscountValue(discountValue);
        String sanitizedCode = sanitizeCode(code);
        validateCode(sanitizedCode);
        validateDescription(description);

        return new Coupon(
                UUID.randomUUID(),
                sanitizedCode,
                description.trim(),
                discountValue,
                expirationDate,
                Boolean.TRUE.equals(published),
                false,
                false
        );
    }

    // O metodo delete utiliza a abordagem de exclusão logica, conhecida como "soft delete". Em vez de remover fisicamente o registro do banco de dados, ele marca o cupom como excluído definindo o campo deleted como true. Isso permite manter um histórico completo dos cupons, incluindo aqueles que foram excluídos, e evita problemas relacionados à integridade referencial que podem ocorrer com exclusões físicas.
    public void delete() {
        if (this.deleted) {
            throw new BusinessException("Coupon already deleted");
        }
        this.deleted = true;
    }
    // O metodo getStatus leva em consideração o estado de exclusão e expiração do cupom para determinar seu status atual
    // Se o cupom estiver marcado como excluído, ele retorna DELETED. Caso contrário, verifica se a data de expiração já passou em relação ao relógio fornecido. Se estiver expirado, retorna INACTIVE. Caso contrário, retorna ACTIVE.
    public CouponStatus getStatus(Clock clock) {
        if (this.deleted) {
            return CouponStatus.DELETED;
        }



        if (this.expirationDate.isBefore(Instant.now(clock))) {
            return CouponStatus.INACTIVE;
        }

        return CouponStatus.ACTIVE;
    }

    // O metodo sanitizeCode é responsável por limpar o código do cupom, removendo quaisquer caracteres que não sejam alfanuméricos e convertendo-o para maiúsculas. Isso garante que o código do cupom seja consistente e fácil de comparar, independentemente de como o usuário o insira. Além disso, ele lança uma exceção se o código for nulo, garantindo que um código válido seja sempre fornecido.
    private static String sanitizeCode(String code) {
        if (code == null) {
            throw new BusinessException("Code is required");
        }
        // Ele retorna o código limpo, removendo caracteres especiais e convertendo para maiúsculas, garantindo que o código do cupom seja consistente e fácil de comparar, independentemente de como o usuário o insira.
        return code.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
    }

    // o validaCode é responsavel por garantir que o codigo do cupom atenda os requesitos de formato, contendo exatamente 6 caracteres alfanumericos.
    private static void validateCode(String code) {
        if (code.length() != 6) {
            throw new BusinessException("Coupon code must contain exactly 6 alphanumeric characters");
        }
    }

    private static void validateDescription(String description) {
        if (description == null || description.chars().allMatch(ch -> Character.isWhitespace(ch) || Character.isSpaceChar(ch))) {
            throw new BusinessException("Description is required");
        }
    }

    private static void validateDiscountValue(BigDecimal discountValue) {
        if (discountValue == null || discountValue.compareTo(new BigDecimal("0.5")) < 0) {
            throw new BusinessException("Discount value must be at least 0.5");
        }
    }

    private static void validateExpirationDate(Instant expirationDate, Clock clock) {
        Objects.requireNonNull(clock, "Clock is required");
        if (expirationDate == null) {
            throw new BusinessException("Expiration date is required");
        }

        if (expirationDate.isBefore(Instant.now(clock))) {
            throw new BusinessException("Expiration date cannot be in the past");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public Instant getExpirationDate() {
        return expirationDate;
    }

    public boolean isPublished() {
        return published;
    }

    public boolean isRedeemed() {
        return redeemed;
    }

    public boolean isDeleted() {
        return deleted;
    }
}