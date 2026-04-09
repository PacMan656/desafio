package com.example.service;

import com.example.domain.enums.CouponStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


import com.example.domain.Coupon;
import com.example.dto.CouponRequestDTO;
import com.example.dto.CouponResponseDTO;
import com.example.exception.BusinessException;
import com.example.repository.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository repository;

    @Mock
    private Clock clock;

    @InjectMocks
    private CouponService service;

    private Instant fixedInstant;

    @BeforeEach
    void setUp() {
        // Fixando o tempo para testes que dependem de validação de data
        fixedInstant = LocalDateTime.of(2023, 10, 10, 10, 0)
                .toInstant(ZoneOffset.UTC);

        lenient().when(clock.instant()).thenReturn(fixedInstant);
        lenient().when(clock.getZone()).thenReturn(ZoneOffset.UTC);
    }

    @Test
    @DisplayName("Deve criar um cupom com sucesso quando o código não existe")
    void create_ShouldReturnResponseDTO_WhenCodeIsUnique() {
        // Arrange
        var request = new CouponRequestDTO(
                "DISCOUNT20",
                "20% OFF",
                new BigDecimal("20.00"),
                LocalDate.now().plusDays(5),
                true
        );

        when(repository.existsByCode(request.code())).thenReturn(false);
        when(repository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CouponResponseDTO response = service.create(request);

        // Assert
        assertNotNull(response);
        assertEquals(request.code(), response.code());
        verify(repository, times(1)).save(any(Coupon.class));
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar criar cupom com código duplicado")
    void create_ShouldThrowException_WhenCodeAlreadyExists() {
        // Arrange
        var request = new CouponRequestDTO("DUPLICATED", "Desc", BigDecimal.TEN, LocalDate.now(), true);
        when(repository.existsByCode(anyString())).thenReturn(true);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> service.create(request));
        assertEquals("Coupon code already exists", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Deve encontrar um cupom por ID com sucesso")
    void findById_ShouldReturnResponse_WhenIdExists() {
        // O teste é
        UUID id = UUID.randomUUID();
        // Mocking do domínio (assumindo que Coupon tem um construtor ou builder acessível para teste)
        Coupon coupon = mock(Coupon.class);
        when(coupon.getId()).thenReturn(id);
        when(coupon.getCode()).thenReturn("PROMO10");
        when(coupon.getStatus(any())).thenReturn(CouponStatus.ACTIVE); // Exemplo de enum

        when(repository.findById(id)).thenReturn(Optional.of(coupon));

        // Act
        CouponResponseDTO response = service.findById(id);

        // Assert
        assertNotNull(response);
        assertEquals("PROMO10", response.code());
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar ID inexistente")
    void findById_ShouldThrowException_WhenIdNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BusinessException.class, () -> service.findById(id));
    }

    @Test
    @DisplayName("Deve realizar a exclusão lógica do cupom")
    void delete_ShouldCallDeleteMethodOnDomain() {
        // Arrange
        UUID id = UUID.randomUUID();
        Coupon coupon = mock(Coupon.class);
        when(repository.findById(id)).thenReturn(Optional.of(coupon));

        // Act
        service.delete(id);

        // Assert
        verify(coupon, times(1)).delete();
        verify(repository, times(1)).save(coupon);
    }
}