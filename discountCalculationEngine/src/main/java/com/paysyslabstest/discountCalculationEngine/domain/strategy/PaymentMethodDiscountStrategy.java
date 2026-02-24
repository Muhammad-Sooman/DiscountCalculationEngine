package com.paysyslabstest.discountCalculationEngine.domain.strategy;

import com.paysyslabstest.discountCalculationEngine.domain.enums.PaymentMethods;
import com.paysyslabstest.discountCalculationEngine.dtos.AppliedRule;
import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;

public class PaymentMethodDiscountStrategy implements DiscountStrategy {

    @Override
    public double calculateDiscount(CartDto cart, double runningTotal, java.util.List<AppliedRule> appliedRules) {
        if (cart.getPaymentMethod() == PaymentMethods.WALLET && runningTotal >= 5000) {
            double discount = 100.0;
            appliedRules.add(AppliedRule.builder()
                    .ruleName("Payment Method Discount")
                    .discountAmount(discount)
                    .description("Flat 100 off for WALLET payment (cart \u2265 5,000)")
                    .build());
            return discount;
        }
        return 0;
    }
}
