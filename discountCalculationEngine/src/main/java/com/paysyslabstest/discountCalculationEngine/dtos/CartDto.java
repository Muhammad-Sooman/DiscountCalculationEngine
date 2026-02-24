package com.paysyslabstest.discountCalculationEngine.dtos;

import java.util.List;

import com.paysyslabstest.discountCalculationEngine.domain.enums.CustomerTiers;
import com.paysyslabstest.discountCalculationEngine.domain.enums.PaymentMethods;
import com.paysyslabstest.discountCalculationEngine.domain.model.CartItem;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartDto {
    @NotNull(message = "Customer tier is required")
    private CustomerTiers customerTiers;

    @NotEmpty(message = "Cart items cannot be empty")
    @Valid
    private List<CartItem> items;

    @NotNull(message = "Payment method is required")
    private PaymentMethods paymentMethod;

    private String couponCode;
}
