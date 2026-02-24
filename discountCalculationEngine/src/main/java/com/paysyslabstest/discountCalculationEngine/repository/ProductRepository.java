package com.paysyslabstest.discountCalculationEngine.repository;

import com.paysyslabstest.discountCalculationEngine.domain.model.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductModel, Long> {
    ProductModel findBySku(String sku);
}
