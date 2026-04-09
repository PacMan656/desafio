package com.example.domain;

import com.example.domain.entity.CouponStatus;
import com.example.exception.BusinessException;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "cupons")
@Getter
@SQLDelete(sql = "UPDATE cupons SET status = 'DELETED' WHERE id = ?")
@Where(clause = "status <> 'DELETED'")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private LocalDate expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponStatus status;

    @Column(nullable = false)
    private boolean published;

    @Column(nullable = false)
    private boolean redeemed;

    // Construtor de proteção do Hiber
    protected Coupon(){}

    private Coupon(String code, String description, BigDecimal discountValue, LocalDate expirationDate, Boolean published){
        this.code = code;
        this.description = description;
        this.discountValue = discountValue;
        this.expirationDate = expirationDate;
        this.status = CouponStatus.ACTIVE;
        this.published = (published != null) ? published : false;
        this.redeemed = false;
    }

    //Um cupom pode ser cadastrado a qualquer momento e possui como obrigatórios os campos:
    public static Coupon create(String code, String description, BigDecimal discountValue,
                                LocalDate expirationDate, Boolean published){

        validateExpirationDate(expirationDate);
        validateDiscountValue(discountValue);
        String sanitizedCode = sanitizeCode(code);

        if(description == null || description.isBlank()){
            throw new BusinessException("Description is mandatory.");
        }
        return new Coupon(sanitizedCode,description, discountValue, expirationDate, published);
    }

    // O cupom nunca pode ser criado com data de expiração no passado.
    private static void validateExpirationDate(LocalDate date){
        if(date == null || date.isBefore(LocalDate.now())){
            throw new BusinessException("");
        }

    }

    //
    private static void validateDiscountValue(BigDecimal discountValue){
        if(discountValue == null || discountValue.compareTo(new BigDecimal("0.5")) < 0){
            throw new BusinessException("");
        }
    }

    //
    private static String sanitizeCode(String code){
        if(code == null) throw new BusinessException("Code is required");

        String limpar = code.replaceAll("[^a-zA-Z0-9]", "");

        if(limpar.length() !=6){
            throw new BusinessException("Minimum discount value is 0.5");
        }
        return limpar.toUpperCase();
    }

    public void delete(){
        if(this.status == CouponStatus.DELETED){
            throw new BusinessException("");
        }
    }

    public void maskAsRedeemed(){
        if(this.redeemed){
            throw new BusinessException("");
        }
        if(this.expirationDate.isBefore(LocalDate.now())){
            throw new BusinessException("");
        }
        this.redeemed = true;
    }
}
