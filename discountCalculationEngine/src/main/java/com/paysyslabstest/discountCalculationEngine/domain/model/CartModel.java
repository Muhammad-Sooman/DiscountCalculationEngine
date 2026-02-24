package com.paysyslabstest.discountCalculationEngine.domain.model;

import com.paysyslabstest.discountCalculationEngine.domain.enums.PaymentMethods;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class CartModel {
    private CustomerModel customer;
    private List<CartItem> items;
    private PaymentMethods paymentMethod;
    private String couponCode;
}
