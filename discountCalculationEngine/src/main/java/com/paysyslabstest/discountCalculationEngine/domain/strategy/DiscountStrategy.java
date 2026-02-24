package com.paysyslabstest.discountCalculationEngine.domain.strategy;

import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;

import java.util.List;
import com.paysyslabstest.discountCalculationEngine.dtos.AppliedRule;

public interface DiscountStrategy {
    /**
     * Calculates the discount amount based on the cart and current running total.
     * 
     * @param cart         The cart containing items and other details.
     * @param runningTotal The subtotal after previously applied discounts.
     * @param appliedRules A list to collect information about applied rules.
     * @return The discount amount to be subtracted.
     */
    double calculateDiscount(CartDto cart, double runningTotal, List<AppliedRule> appliedRules);
}
