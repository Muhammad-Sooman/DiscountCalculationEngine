package com.paysyslabstest.discountCalculationEngine.service;

import com.paysyslabstest.discountCalculationEngine.config.RuleConfig;
import com.paysyslabstest.discountCalculationEngine.domain.enums.Category;
import com.paysyslabstest.discountCalculationEngine.domain.model.CartItem;
import com.paysyslabstest.discountCalculationEngine.domain.model.CartModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DiscountService {

    private final RuleConfig ruleConfig;

    public Map<String, Object> calculateDiscount(CartModel cart) {
        double subtotal = cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity())
                .sum();

        double currentAmount = subtotal;
        Map<String, Double> discounts = new HashMap<>();

        // Rule 1: Customer Tier Discount
        double rule1Discount = calculateRule1(cart);
        discounts.put("Customer Tier Discount", rule1Discount);
        currentAmount -= rule1Discount;

        // Rule 2: Category Promotion
        double rule2Discount = calculateRule2(cart);
        discounts.put("Category Promotion", rule2Discount);
        currentAmount -= rule2Discount;

        // Rule 3: Coupon Code
        double rule3Discount = calculateRule3(cart, currentAmount);
        discounts.put("Coupon Discount", rule3Discount);
        currentAmount -= rule3Discount;

        // Rule 4: Payment Method
        double rule4Discount = calculateRule4(cart);
        discounts.put("Payment Method Discount", rule4Discount);
        currentAmount -= rule4Discount;

        double totalDiscount = subtotal - currentAmount;
        
        Map<String, Object> response = new HashMap<>();
        response.put("subtotal", subtotal);
        response.put("discounts", discounts);
        response.put("totalDiscount", totalDiscount);
        response.put("finalAmount", Math.max(0, currentAmount));

        return response;
    }

    private double calculateRule1(CartModel cart) {
        if (cart.getCustomer() == null || cart.getCustomer().getCustomerTier() == null) return 0;
        
        RuleConfig.CustomerTierDiscountConfig config = ruleConfig.getCustomerTierDiscount();
        Double percent = config.getDiscountForTier(cart.getCustomer().getCustomerTier());
        
        if (percent == null || percent <= 0) return 0;

        return cart.getItems().stream()
                .filter(item -> !config.getExcludedCategories().contains(item.getProduct().getCategory()))
                .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity() * (percent / 100.0))
                .sum();
    }

    private double calculateRule2(CartModel cart) {
        double totalRule2Discount = 0;
        Map<Category, RuleConfig.CategoryPromotionConfig> promoConfig = ruleConfig.getCategoryPromotion();

        // ELECTRONICS: If electronics subtotal >= 50,000 => 7% off electronics
        if (promoConfig.containsKey(Category.ELECTRONICS)) {
            RuleConfig.CategoryPromotionConfig electronicsConfig = promoConfig.get(Category.ELECTRONICS);
            double electronicsSubtotal = cart.getItems().stream()
                    .filter(item -> item.getProduct().getCategory() == Category.ELECTRONICS)
                    .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity())
                    .sum();
            
            if (electronicsSubtotal >= electronicsConfig.getMinSubtotal()) {
                totalRule2Discount += electronicsSubtotal * (electronicsConfig.getDiscountPercent() / 100.0);
            }
        }

        // FASHION: Buy 2+ items => 15% off fashion subtotal
        if (promoConfig.containsKey(Category.FASHION)) {
            RuleConfig.CategoryPromotionConfig fashionConfig = promoConfig.get(Category.FASHION);
            int fashionQuantity = cart.getItems().stream()
                    .filter(item -> item.getProduct().getCategory() == Category.FASHION)
                    .mapToInt(CartItem::getQuantity)
                    .sum();
            
            if (fashionQuantity >= fashionConfig.getMinQuantity()) {
                double fashionSubtotal = cart.getItems().stream()
                        .filter(item -> item.getProduct().getCategory() == Category.FASHION)
                        .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity())
                        .sum();
                totalRule2Discount += fashionSubtotal * (fashionConfig.getDiscountPercent() / 100.0);
            }
        }

        return totalRule2Discount;
    }

    private double calculateRule3(CartModel cart, double remainingAmount) {
        if (cart.getCouponCode() == null || !ruleConfig.getCoupon().containsKey(cart.getCouponCode())) return 0;

        RuleConfig.CouponConfig couponConfig = ruleConfig.getCoupon().get(cart.getCouponCode());
        double discount = remainingAmount * (couponConfig.getDiscountPercent() / 100.0);
        return Math.min(discount, couponConfig.getMaxDiscount());
    }

    private double calculateRule4(CartModel cart) {
        if (cart.getPaymentMethod() == null || !ruleConfig.getPaymentMethod().containsKey(cart.getPaymentMethod())) return 0;

        return ruleConfig.getPaymentMethod().get(cart.getPaymentMethod()).getFlatDiscount();
    }
}
