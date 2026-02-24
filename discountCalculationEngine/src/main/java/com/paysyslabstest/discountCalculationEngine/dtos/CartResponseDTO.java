package com.paysyslabstest.discountCalculationEngine.dtos;

import java.util.List;

import com.paysyslabstest.discountCalculationEngine.domain.enums.CustomerTiers;
import com.paysyslabstest.discountCalculationEngine.domain.enums.PaymentMethods;
import com.paysyslabstest.discountCalculationEngine.domain.model.CartItem;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponseDTO {
    private CustomerTiers customerTier;
    private List<CartItem> items;
    private PaymentMethods paymentMethod;
    private String couponCode;
    private double totalAmount;
    private double discountAmount;
    private double finalAmount;
    private List<AppliedRule> appliedRules;
    private String warning;
}
