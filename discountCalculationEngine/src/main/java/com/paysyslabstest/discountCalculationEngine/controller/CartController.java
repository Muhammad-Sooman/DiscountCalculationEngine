package com.paysyslabstest.discountCalculationEngine.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paysyslabstest.discountCalculationEngine.domain.service.CartService;
import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;
import com.paysyslabstest.discountCalculationEngine.dtos.CartResponseDTO;
import com.paysyslabstest.discountCalculationEngine.utils.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("v1/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/order")
    public ResponseEntity<ApiResponse<CartResponseDTO>> confirmOrder(@Valid @RequestBody(required = true) CartDto cartDto) {
        CartResponseDTO responseDTO = cartService.calculate(cartDto);
        return new ResponseEntity<>(ApiResponse.success("Order confirmed successfully", responseDTO), HttpStatus.OK);
    }
}
