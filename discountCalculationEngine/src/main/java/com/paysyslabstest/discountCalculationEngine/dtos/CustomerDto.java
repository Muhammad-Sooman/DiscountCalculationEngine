package com.paysyslabstest.discountCalculationEngine.dtos;

import com.paysyslabstest.discountCalculationEngine.domain.enums.CustomerTiers;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDto {
    private Long id;
    @NotBlank(message = "Customer name is required")
    private String name;
    @NotBlank(message = "Customer email is required")
    @Email(message = "Invalid email address")
    private String email;
    @NotNull(message = "Customer tier is required")
    private CustomerTiers customerTier;
}
