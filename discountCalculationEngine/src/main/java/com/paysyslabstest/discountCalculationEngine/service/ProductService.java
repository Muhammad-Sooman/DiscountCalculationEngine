package com.paysyslabstest.discountCalculationEngine.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.paysyslabstest.discountCalculationEngine.domain.model.ProductModel;
import com.paysyslabstest.discountCalculationEngine.dtos.ProductDto;
import com.paysyslabstest.discountCalculationEngine.repository.ProductRepository;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public ProductDto getProductById(Long id) {
        ProductModel product = productRepository.getReferenceById(id);
        if(product == null) {
            throw new RuntimeException("Product not found");
        }
        ProductDto productDto = new ProductDto();
        productDto.setId(product.getId());
        productDto.setSku(product.getSku());
        productDto.setName(product.getName());
        productDto.setCategory(product.getCategory());
        productDto.setUnitPrice(product.getUnitPrice());
        return productDto;
    }

    public ProductDto getProductBySku(String sku) {
        if (sku == null) {
            throw new RuntimeException("Product sku is required");
        }
        ProductModel product = productRepository.findBySku(sku);
        if(product == null) {
            throw new RuntimeException("Product not found");
        }
        ProductDto productDto = new ProductDto();
        productDto.setId(product.getId());
        productDto.setSku(product.getSku());
        productDto.setName(product.getName());
        productDto.setCategory(product.getCategory());
        productDto.setUnitPrice(product.getUnitPrice());
        return productDto;
    }

    public ProductDto addProduct(ProductDto productDto) {
        ProductModel getProductBySku = productRepository.findBySku(productDto.getSku());
        if (getProductBySku != null) {
            throw new RuntimeException("Product already exists");
        }

        ProductModel product = new ProductModel();
        product.setSku(productDto.getSku());
        product.setName(productDto.getName());
        product.setCategory(productDto.getCategory());
        product.setUnitPrice(productDto.getUnitPrice());
        ProductModel savedProduct = productRepository.save(product);
        ProductDto savedProductDto = new ProductDto();
        savedProductDto.setId(savedProduct.getId());
        savedProductDto.setSku(savedProduct.getSku());
        savedProductDto.setName(savedProduct.getName());
        savedProductDto.setCategory(savedProduct.getCategory());
        savedProductDto.setUnitPrice(savedProduct.getUnitPrice());
        return savedProductDto;
    }

    public void deleteProduct(Long id) {
        if (id == null) {
            throw new RuntimeException("Product id is required");
        }
        ProductModel product = productRepository.getReferenceById(id);
        if(product == null) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }
}
