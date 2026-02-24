package com.paysyslabstest.discountCalculationEngine.domain.strategy;

import com.paysyslabstest.discountCalculationEngine.domain.enums.Category;
import com.paysyslabstest.discountCalculationEngine.dtos.AppliedRule;
import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;

public class CategoryPromotionStrategy implements DiscountStrategy {

    @Override
    public double calculateDiscount(CartDto cart, double runningTotal, java.util.List<AppliedRule> appliedRules) {
        double electronicsDiscount = calculateElectronicsDiscount(cart, appliedRules);
        double fashionDiscount = calculateFashionDiscount(cart, appliedRules);

        return electronicsDiscount + fashionDiscount;
    }

    private double calculateElectronicsDiscount(CartDto cart, java.util.List<AppliedRule> appliedRules) {
        double electronicsSubtotal = cart.getItems().stream()
                .filter(item -> item.getProduct().getCategory() == Category.ELECTRONICS)
                .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity())
                .sum();

        if (electronicsSubtotal >= 50000) {
            double discount = electronicsSubtotal * 0.07;
            appliedRules.add(AppliedRule.builder()
                    .ruleName("Electronics Promotion")
                    .discountAmount(discount)
                    .description("7% off electronics for subtotal \u2265 50,000")
                    .build());
            return discount;
        }
        return 0;
    }

    private double calculateFashionDiscount(CartDto cart, java.util.List<AppliedRule> appliedRules) {
        long fashionQuantity = cart.getItems().stream()
                .filter(item -> item.getProduct().getCategory() == Category.FASHION)
                .mapToLong(item -> item.getQuantity())
                .sum();

        if (fashionQuantity >= 2) {
            double fashionSubtotal = cart.getItems().stream()
                    .filter(item -> item.getProduct().getCategory() == Category.FASHION)
                    .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity())
                    .sum();
            double discount = fashionSubtotal * 0.15;
            appliedRules.add(AppliedRule.builder()
                    .ruleName("Fashion Promotion")
                    .discountAmount(discount)
                    .description("15% off fashion for buying 2+ items")
                    .build());
            return discount;
        }
        return 0;
    }
}
