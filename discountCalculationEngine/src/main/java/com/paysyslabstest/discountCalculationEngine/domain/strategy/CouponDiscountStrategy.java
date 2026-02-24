package com.paysyslabstest.discountCalculationEngine.domain.strategy;

import com.paysyslabstest.discountCalculationEngine.dtos.AppliedRule;
import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;

public class CouponDiscountStrategy implements DiscountStrategy {

    private static final String WELCOME_COUPON = "WELCOME10";

    @Override
    public double calculateDiscount(CartDto cart, double runningTotal, java.util.List<AppliedRule> appliedRules) {
        if (WELCOME_COUPON.equalsIgnoreCase(cart.getCouponCode())) {
            double discount = runningTotal * 0.10;
            double finalDiscount = Math.min(discount, 2000);
            if (finalDiscount > 0) {
                appliedRules.add(AppliedRule.builder()
                        .ruleName("Coupon Discount")
                        .discountAmount(finalDiscount)
                        .description("WELCOME10: 10% off subtotal (max 2,000)")
                        .build());
            }
            return finalDiscount;
        }
        return 0;
    }
}
