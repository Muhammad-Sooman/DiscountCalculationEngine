package com.paysyslabstest.discountCalculationEngine.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paysyslabstest.discountCalculationEngine.dtos.ProductDto;
import com.paysyslabstest.discountCalculationEngine.service.ProductService;
import com.paysyslabstest.discountCalculationEngine.utils.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor

@RequestMapping("v1/api/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDto>> addProduct(
            @Valid @RequestBody ProductDto productDto) {

        ProductDto savedProduct = productService.addProduct(productDto);

        return new ResponseEntity<>(ApiResponse.success("Product Created Successfully", savedProduct), HttpStatus.CREATED);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductDto>> getProductById(@PathVariable Long productId) {
        ProductDto product = productService.getProductById(productId);
        return new ResponseEntity<>(ApiResponse.success("Product fetched successfully", product), HttpStatus.OK);
    }

    @GetMapping("/sku/{productSku}")
    public ResponseEntity<ApiResponse<ProductDto>> getProductBySku(@PathVariable String productSku) {
        ProductDto product = productService.getProductBySku(productSku);
        return new ResponseEntity<>(ApiResponse.success("Product fetched successfully", product), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return new ResponseEntity<>(ApiResponse.success("Product deleted successfully", null), HttpStatus.OK);
    }
}
