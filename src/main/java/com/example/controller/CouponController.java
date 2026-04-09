package com.example.controller;

import com.example.dto.CouponResponseDTO;
import com.example.dto.CouponRequestDTO;
import com.example.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coupon")
public class CoupomController {

    private final CouponService service;

    public CouponController(CouponService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CouponResponseDTO> create(@RequestBody @Valid CouponRequestDTO request){
        CouponResponseDTO responseDTO = service.create(request);
    }
}
