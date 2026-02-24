package com.paysyslabstest.discountCalculationEngine.domain.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Valid
    @NotNull(message = "Product details are required")
    private ProductModel product;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;
}
