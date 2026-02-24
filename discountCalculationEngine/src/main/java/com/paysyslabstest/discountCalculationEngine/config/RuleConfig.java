package com.paysyslabstest.discountCalculationEngine.config;

import com.paysyslabstest.discountCalculationEngine.domain.enums.Category;
import com.paysyslabstest.discountCalculationEngine.domain.enums.CustomerTiers;
import com.paysyslabstest.discountCalculationEngine.domain.enums.PaymentMethods;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class RuleConfig {
    private CustomerTierDiscountConfig customerTierDiscount;
    private Map<Category, CategoryPromotionConfig> categoryPromotion;
    private Map<String, CouponConfig> coupon;
    private Map<PaymentMethods, PaymentMethodConfig> paymentMethod;

    @Data
    public static class CustomerTierDiscountConfig {
        @com.fasterxml.jackson.annotation.JsonProperty("SILVER")
        private Double silverPercent;
        @com.fasterxml.jackson.annotation.JsonProperty("GOLD")
        private Double goldPercent;
        private List<Category> excludedCategories;

        public Double getDiscountForTier(CustomerTiers tier) {
            if (tier == CustomerTiers.SILVER)
                return silverPercent;
            if (tier == CustomerTiers.GOLD)
                return goldPercent;
            return null;
        }
    }

    @Data
    public static class CategoryPromotionConfig {
        private double minSubtotal;
        private int minQuantity;
        private double discountPercent;
    }

    @Data
    public static class CouponConfig {
        private double discountPercent;
        private double maxDiscount;
    }

    @Data
    public static class PaymentMethodConfig {
        private double flatDiscount;
    }
}
