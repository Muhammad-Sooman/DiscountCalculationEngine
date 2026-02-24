package com.paysyslabstest.discountCalculationEngine.domain.service;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

import com.paysyslabstest.discountCalculationEngine.domain.enums.Category;
import com.paysyslabstest.discountCalculationEngine.domain.enums.CustomerTiers;
import com.paysyslabstest.discountCalculationEngine.domain.enums.PaymentMethods;
import com.paysyslabstest.discountCalculationEngine.domain.model.CartItem;
import com.paysyslabstest.discountCalculationEngine.domain.model.ProductModel;
import com.paysyslabstest.discountCalculationEngine.dtos.CartDto;
import com.paysyslabstest.discountCalculationEngine.dtos.CartResponseDTO;
// import com.paysyslabstest.discountCalculationEngine.repository.ProductRepository;

class CartTest {

    private CartService cartService;
    // private ProductRepository productRepository;

    // @BeforeEach
    // void setUp() {
    //     productRepository = Mockito.mock(ProductRepository.class);
    //     when(productRepository.findBySku(anyString()))
    //     .thenReturn(null);
    //     cartService = new CartService(productRepository);
    // }

    @Test
    void testBasicCalculationNoDiscounts() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.REGULAR);
        cart.setPaymentMethod(PaymentMethods.CASH);

        ProductModel grocery = ProductModel.builder().category(Category.GROCERY).unitPrice(100).build();
        cart.setItems(Arrays.asList(new CartItem(grocery, 1)));

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(100.0, response.getTotalAmount());
        assertEquals(0.0, response.getDiscountAmount());
        assertEquals(100.0, response.getFinalAmount());
    }

    @Test
    void testTierDiscountSilverNonGrocery() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.SILVER); // 5%
        cart.setPaymentMethod(PaymentMethods.CASH);

        ProductModel other = ProductModel.builder().category(Category.OTHER).unitPrice(1000).build();
        cart.setItems(Arrays.asList(new CartItem(other, 1)));

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(1000.0, response.getTotalAmount());
        assertEquals(50.0, response.getDiscountAmount());
        assertEquals(950.0, response.getFinalAmount());
    }

    @Test
    void testMixedTierDiscountGroceryExcluded() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.GOLD); // 10%
        cart.setPaymentMethod(PaymentMethods.CASH);

        ProductModel other = ProductModel.builder().category(Category.OTHER).unitPrice(1000).build();
        ProductModel grocery = ProductModel.builder().category(Category.GROCERY).unitPrice(500).build();

        cart.setItems(Arrays.asList(
                new CartItem(other, 1), // 1000 * 0.1 = 100
                new CartItem(grocery, 1) // 500 * 0 = 0
        ));

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(1500.0, response.getTotalAmount());
        assertEquals(100.0, response.getDiscountAmount());
        assertEquals(1400.0, response.getFinalAmount());
    }

    @Test
    void testElectronicsPromotion() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.REGULAR);
        cart.setPaymentMethod(PaymentMethods.CASH);

        ProductModel laptop = ProductModel.builder().category(Category.ELECTRONICS).unitPrice(60000).build();
        cart.setItems(Arrays.asList(new CartItem(laptop, 1))); // 60000 * 0.07 = 4200

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(60000.0, response.getTotalAmount());
        assertEquals(4200.0, response.getDiscountAmount());
        assertEquals(55800.0, response.getFinalAmount());
    }

    @Test
    void testFashionPromotion() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.REGULAR);
        cart.setPaymentMethod(PaymentMethods.CASH);

        ProductModel shirt = ProductModel.builder().category(Category.FASHION).unitPrice(1000).build();
        cart.setItems(Arrays.asList(new CartItem(shirt, 2))); // (2 * 1000) * 0.15 = 300

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(2000.0, response.getTotalAmount());
        assertEquals(300.0, response.getDiscountAmount());
        assertEquals(1700.0, response.getFinalAmount());
    }

    @Test
    void testCouponDiscountStacking() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.GOLD); // 10% off 10000 => 1000
        cart.setPaymentMethod(PaymentMethods.CASH);
        cart.setCouponCode("WELCOME10"); // 10% off (10000 - 1000) => 900

        ProductModel other = ProductModel.builder().category(Category.OTHER).unitPrice(10000).build();
        cart.setItems(Arrays.asList(new CartItem(other, 1)));

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(10000.0, response.getTotalAmount());
        assertEquals(1900.0, response.getDiscountAmount());
        assertEquals(8100.0, response.getFinalAmount());
    }

    @Test
    void testCouponMaxDiscount() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.REGULAR);
        cart.setPaymentMethod(PaymentMethods.CASH);
        cart.setCouponCode("WELCOME10");

        ProductModel luxury = ProductModel.builder().category(Category.OTHER).unitPrice(50000).build();
        cart.setItems(Arrays.asList(new CartItem(luxury, 1))); // 10% of 50000 = 5000, capped at 2000

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(50000.0, response.getTotalAmount());
        assertEquals(2000.0, response.getDiscountAmount());
        assertEquals(48000.0, response.getFinalAmount());
    }

    @Test
    void testWalletPaymentDiscount() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.REGULAR);
        cart.setPaymentMethod(PaymentMethods.WALLET); // additional 100 if final >= 5000

        ProductModel item = ProductModel.builder().category(Category.OTHER).unitPrice(6000).build();
        cart.setItems(Arrays.asList(new CartItem(item, 1)));

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(6000.0, response.getTotalAmount());
        assertEquals(100.0, response.getDiscountAmount());
        assertEquals(5900.0, response.getFinalAmount());
    }

    @Test
    void testWalletPaymentThresholdNotReached() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.REGULAR);
        cart.setPaymentMethod(PaymentMethods.WALLET);

        ProductModel item = ProductModel.builder().category(Category.OTHER).unitPrice(4000).build();
        cart.setItems(Arrays.asList(new CartItem(item, 1)));

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(4000.0, response.getTotalAmount());
        assertEquals(0.0, response.getDiscountAmount());
        assertEquals(4000.0, response.getFinalAmount());
    }

    @Test
    void testRounding() {
        CartDto cart = new CartDto();
        cart.setCustomerTiers(CustomerTiers.SILVER); // 5%
        cart.setPaymentMethod(PaymentMethods.CASH);

        ProductModel item = ProductModel.builder().category(Category.OTHER).unitPrice(123.45).build();
        cart.setItems(Arrays.asList(new CartItem(item, 1))); // 123.45 * 0.05 = 6.1725 -> final 117.2775 -> rounded
                                                             // 117.0

        CartResponseDTO response = cartService.calculate(cart);

        assertEquals(123.45, response.getTotalAmount());
        assertEquals(117.0, response.getFinalAmount());
        assertEquals(6.45, response.getDiscountAmount()); // 123.45 - 117.0 = 6.45
    }
}
