package com.paysyslabstest.discountCalculationEngine.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.paysyslabstest.discountCalculationEngine.domain.model.CartItem;
import com.paysyslabstest.discountCalculationEngine.domain.model.ProductModel;
import com.paysyslabstest.discountCalculationEngine.domain.strategy.CategoryPromotionStrategy;
import com.paysyslabstest.discountCalculationEngine.domain.strategy.CouponDiscountStrategy;
import com.paysyslabstest.discountCalculationEngine.domain.strategy.DiscountStrategy;
import com.paysyslabstest.discountCalculationEngine.domain.strategy.PaymentMethodDiscountStrategy;
import com.paysyslabstest.discountCalculationEngine.domain.strategy.TierDiscountStrategy;
import com.paysyslabstest.discountCalculationEngine.dtos.AppliedRule;
import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;
import com.paysyslabstest.discountCalculationEngine.dtos.CartResponseDTO;
import com.paysyslabstest.discountCalculationEngine.repository.ProductRepository;

@Service
public class CartService {

    private final ProductRepository productRepository;
    private final List<DiscountStrategy> primaryStrategies;
    private final DiscountStrategy couponStrategy;
    private final DiscountStrategy paymentStrategy;

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;

        // Tier and Category promotions stack and apply first
        this.primaryStrategies = new ArrayList<>();
        this.primaryStrategies.add(new TierDiscountStrategy());
        this.primaryStrategies.add(new CategoryPromotionStrategy());

        // Coupon applies after Rule 1 & Rule 2
        this.couponStrategy = new CouponDiscountStrategy();

        // Payment method applies last
        this.paymentStrategy = new PaymentMethodDiscountStrategy();
    }

    public CartResponseDTO calculate(CartDto cart) {
        // Populate missing product data (like ID) from database based on SKU
        if (cart.getItems() != null) {
            cart.getItems().forEach(item -> {
                if (item.getProduct() != null && item.getProduct().getId() == null
                        && item.getProduct().getSku() != null) {
                    ProductModel dbProduct
                            = productRepository.findBySku(item.getProduct().getSku());

                    if (dbProduct != null) {
                        item.getProduct().setId(dbProduct.getId());
                    }
                    // productRepository.findBySku(item.getProduct().getSku())
                    //         .ifPresent(dbProduct -> item.getProduct().setId(dbProduct.getId()));
                }
            });
        }

        // Validation: No negative prices, quantity > 0
        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0 for SKU: "
                        + (item.getProduct() != null ? item.getProduct().getSku() : "unknown"));
            }
            if (item.getProduct() != null && item.getProduct().getUnitPrice() < 0) {
                throw new IllegalArgumentException("Unit price cannot be negative for SKU: " + item.getProduct().getSku());
            }
        }

        double subtotal = cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getUnitPrice() * item.getQuantity())
                .sum();

        double totalDiscount = 0;
        List<AppliedRule> appliedRules = new ArrayList<>();

        // 1. Apply Tier and Category discounts (Primary Strategies)
        for (DiscountStrategy strategy : primaryStrategies) {
            totalDiscount += strategy.calculateDiscount(cart, subtotal - totalDiscount, appliedRules);
        }

        // 2. Apply Coupon discount (on remaining amount)
        double amountAfterPrimary = Math.max(0, subtotal - totalDiscount);
        totalDiscount += couponStrategy.calculateDiscount(cart, amountAfterPrimary, appliedRules);

        // Unknown Coupon Handling
        String warning = null;
        if (cart.getCouponCode() != null && !cart.getCouponCode().isEmpty()) {
            boolean couponApplied = appliedRules.stream().anyMatch(r -> "Coupon Discount".equals(r.getRuleName()));
            if (!couponApplied) {
                warning = "Unknown or ineligible coupon code: " + cart.getCouponCode();
            }
        }

        // 3. Apply Payment Method discount (on remaining amount)
        double amountAfterCoupon = Math.max(0, subtotal - totalDiscount);
        totalDiscount += paymentStrategy.calculateDiscount(cart, amountAfterCoupon, appliedRules);

        // Sanity check: Total discount must never exceed subtotal
        totalDiscount = Math.min(totalDiscount, subtotal);
        double rawFinalAmount = Math.max(0, subtotal - totalDiscount);

        // ✅ Rounding to nearest integer (Rule 5)
        BigDecimal subtotalBD = BigDecimal.valueOf(subtotal);
        BigDecimal finalAmountBD = BigDecimal.valueOf(rawFinalAmount)
                .setScale(0, RoundingMode.HALF_UP);

        BigDecimal actualTotalDiscountBD = subtotalBD
                .subtract(finalAmountBD)
                .setScale(2, RoundingMode.HALF_UP);

        double finalAmount = finalAmountBD.doubleValue();
        double actualTotalDiscount = actualTotalDiscountBD.doubleValue();

        return CartResponseDTO.builder()
                .customerTier(cart.getCustomerTiers())
                .items(cart.getItems())
                .paymentMethod(cart.getPaymentMethod())
                .couponCode(cart.getCouponCode())
                .totalAmount(subtotal)
                .discountAmount(actualTotalDiscount)
                .finalAmount(finalAmount)
                .appliedRules(appliedRules)
                .warning(warning)
                .build();
    }
}
