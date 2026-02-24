package com.paysyslabstest.discountCalculationEngine.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppliedRule {
    private String ruleName;
    private double discountAmount;
    private String description;
}
