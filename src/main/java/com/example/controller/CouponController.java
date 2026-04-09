package com.example.controller;

import com.example.dto.CouponRequestDTO;
import com.example.dto.CouponResponseDTO;
import com.example.dto.ApiResponseDTO;
import com.example.service.CouponService;
import jakarta.validation.Valid;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/coupon")
public class CouponController {

    private final CouponService service;

    public CouponController(CouponService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<@NotNull ApiResponseDTO<CouponResponseDTO>> create(@RequestBody @Valid CouponRequestDTO request) {
        CouponResponseDTO response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDTO.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<@NotNull ApiResponseDTO<CouponResponseDTO>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponseDTO.success(service.findById(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<@NotNull ApiResponseDTO<String>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponseDTO.success("Coupon deleted successfully"));
    }
}