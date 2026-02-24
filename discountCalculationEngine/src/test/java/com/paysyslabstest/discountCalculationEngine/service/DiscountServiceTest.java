package com.paysyslabstest.discountCalculationEngine.service;

import com.paysyslabstest.discountCalculationEngine.config.RuleConfig;
import com.paysyslabstest.discountCalculationEngine.domain.enums.Category;
import com.paysyslabstest.discountCalculationEngine.domain.enums.CustomerTiers;
import com.paysyslabstest.discountCalculationEngine.domain.enums.PaymentMethods;
import com.paysyslabstest.discountCalculationEngine.domain.model.CartItem;
import com.paysyslabstest.discountCalculationEngine.domain.model.CartModel;
import com.paysyslabstest.discountCalculationEngine.domain.model.CustomerModel;
import com.paysyslabstest.discountCalculationEngine.domain.model.ProductModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class DiscountServiceTest {

    private DiscountService discountService;
    private RuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        ruleConfig = Mockito.mock(RuleConfig.class);
        discountService = new DiscountService(ruleConfig);

        // Mock Tier Config
        RuleConfig.CustomerTierDiscountConfig tierConfig = new RuleConfig.CustomerTierDiscountConfig();
        tierConfig.setSilverPercent(5.0);
        tierConfig.setGoldPercent(10.0);
        tierConfig.setExcludedCategories(Arrays.asList(Category.GROCERY));
        when(ruleConfig.getCustomerTierDiscount()).thenReturn(tierConfig);

        // Mock Category Promo Config
        Map<Category, RuleConfig.CategoryPromotionConfig> categoryPromo = new HashMap<>();

        RuleConfig.CategoryPromotionConfig electronics = new RuleConfig.CategoryPromotionConfig();
        electronics.setMinSubtotal(50000);
        electronics.setDiscountPercent(7);
        categoryPromo.put(Category.ELECTRONICS, electronics);

        RuleConfig.CategoryPromotionConfig fashion = new RuleConfig.CategoryPromotionConfig();
        fashion.setMinQuantity(2);
        fashion.setDiscountPercent(15);
        categoryPromo.put(Category.FASHION, fashion);

        when(ruleConfig.getCategoryPromotion()).thenReturn(categoryPromo);

        // Mock Coupon Config
        Map<String, RuleConfig.CouponConfig> coupons = new HashMap<>();
        RuleConfig.CouponConfig welcome10 = new RuleConfig.CouponConfig();
        welcome10.setDiscountPercent(10);
        welcome10.setMaxDiscount(2000);
        coupons.put("WELCOME10", welcome10);
        when(ruleConfig.getCoupon()).thenReturn(coupons);

        // Mock Payment Config
        Map<PaymentMethods, RuleConfig.PaymentMethodConfig> paymentMethods = new HashMap<>();
        RuleConfig.PaymentMethodConfig wallet = new RuleConfig.PaymentMethodConfig();
        wallet.setFlatDiscount(100);
        paymentMethods.put(PaymentMethods.WALLET, wallet);
        when(ruleConfig.getPaymentMethod()).thenReturn(paymentMethods);
    }

    @Test
    void testRule1_SilverDiscount_ExcludingGrocery() {
        CustomerModel customer = new CustomerModel();
        customer.setCustomerTier(CustomerTiers.SILVER);
        ProductModel p1 = ProductModel.builder().category(Category.ELECTRONICS).unitPrice(1000).build();
        ProductModel p2 = ProductModel.builder().category(Category.GROCERY).unitPrice(500).build();

        CartModel cart = CartModel.builder()
                .customer(customer)
                .items(Arrays.asList(
                        new CartItem(p1, 1),
                        new CartItem(p2, 1)))
                .build();

        Map<String, Object> result = discountService.calculateDiscount(cart);
        // SILVER 5% on 1000 (Electronics) = 50. Grocery excluded.
        assertEquals(50.0, ((Map) result.get("discounts")).get("Customer Tier Discount"));
    }

    @Test
    void testRule2_ElectronicsPromo() {
        ProductModel p1 = ProductModel.builder().category(Category.ELECTRONICS).unitPrice(60000).build();
        CartModel cart = CartModel.builder()
                .items(Arrays.asList(new CartItem(p1, 1)))
                .build();

        Map<String, Object> result = discountService.calculateDiscount(cart);
        // 7% of 60000 = 4200
        assertEquals(4200.0, ((Map) result.get("discounts")).get("Category Promotion"));
    }

    @Test
    void testRule2_FashionPromo() {
        ProductModel p1 = ProductModel.builder().category(Category.FASHION).unitPrice(1000).build();
        CartModel cart = CartModel.builder()
                .items(Arrays.asList(new CartItem(p1, 2))) // 2 items
                .build();

        Map<String, Object> result = discountService.calculateDiscount(cart);
        // 15% of 2000 = 300
        assertEquals(300.0, ((Map) result.get("discounts")).get("Category Promotion"));
    }

    @Test
    void testRule3_CouponWelcome10_WithMaxDiscount() {
        ProductModel p1 = ProductModel.builder().category(Category.OTHER).unitPrice(50000).build();
        CartModel cart = CartModel.builder()
                .couponCode("WELCOME10")
                .items(Arrays.asList(new CartItem(p1, 1)))
                .build();

        Map<String, Object> result = discountService.calculateDiscount(cart);
        // 10% of 50000 = 5000, but max is 2000
        assertEquals(2000.0, ((Map) result.get("discounts")).get("Coupon Discount"));
    }

    @Test
    void testRule4_WalletAdditionalFlat() {
        ProductModel p1 = ProductModel.builder().category(Category.OTHER).unitPrice(1000).build();
        CartModel cart = CartModel.builder()
                .paymentMethod(PaymentMethods.WALLET)
                .items(Arrays.asList(new CartItem(p1, 1)))
                .build();

        Map<String, Object> result = discountService.calculateDiscount(cart);
        assertEquals(100.0, ((Map) result.get("discounts")).get("Payment Method Discount"));
    }

    @Test
    void testCombinedRules() {
        // GOLD: 10% (Rule 1)
        // Electronics subtotal 60000: 7% (Rule 2)
        // Coupon WELCOME10: 10% (Rule 3)
        // Wallet: 100 (Rule 4)

        CustomerModel customer = new CustomerModel();
        customer.setCustomerTier(CustomerTiers.GOLD);
        ProductModel p1 = ProductModel.builder().category(Category.ELECTRONICS).unitPrice(60000).build();

        CartModel cart = CartModel.builder()
                .customer(customer)
                .items(Arrays.asList(new CartItem(p1, 1)))
                .couponCode("WELCOME10")
                .paymentMethod(PaymentMethods.WALLET)
                .build();

        Map<String, Object> result = discountService.calculateDiscount(cart);

        // Rule 1: 10% of 60000 = 6000. Remaining: 54000
        assertEquals(6000.0, ((Map) result.get("discounts")).get("Customer Tier Discount"));

        // Rule 2: 7% of 60000 = 4200. Remaining: 49800
        assertEquals(4200.0, ((Map) result.get("discounts")).get("Category Promotion"));

        // Rule 3: 10% of 49800 = 4980. Max 2000. Remaining: 47800
        assertEquals(2000.0, ((Map) result.get("discounts")).get("Coupon Discount"));

        // Rule 4: 100. Final: 47700
        assertEquals(100.0, ((Map) result.get("discounts")).get("Payment Method Discount"));

        assertEquals(47700.0, result.get("finalAmount"));
    }
}
