package com.paysyslabstest.discountCalculationEngine.domain.strategy;

import com.paysyslabstest.discountCalculationEngine.domain.enums.Category;
import com.paysyslabstest.discountCalculationEngine.domain.enums.CustomerTiers;
import com.paysyslabstest.discountCalculationEngine.dtos.AppliedRule;
import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;

public class TierDiscountStrategy implements DiscountStrategy {

    @Override
    public double calculateDiscount(CartDto cart, double runningTotal, java.util.List<AppliedRule> appliedRules) {
        CustomerTiers tier = cart.getCustomerTiers();
        if (tier == null || tier == CustomerTiers.REGULAR) {
            return 0;
        }

        double discountRate = 0;
        if (tier == CustomerTiers.SILVER) {
            discountRate = 0.05;
        } else if (tier == CustomerTiers.GOLD) {
            discountRate = 0.10;
        }

        double eligibleSubtotal = cart.getItems().stream()
                .filter(item -> item.getProduct().getCategory() != Category.GROCERY)
                .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity())
                .sum();

        double discount = eligibleSubtotal * discountRate;
        if (discount > 0) {
            appliedRules.add(AppliedRule.builder()
                    .ruleName("Customer Tier Discount")
                    .discountAmount(discount)
                    .description(String.format("%s tier discount (%d%%) on eligible items", tier,
                            (int) (discountRate * 100)))
                    .build());
        }
        return discount;
    }
}
