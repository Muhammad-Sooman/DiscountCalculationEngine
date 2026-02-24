package com.paysyslabstest.discountCalculationEngine.service;

import com.paysyslabstest.discountCalculationEngine.config.RuleConfig;

import tools.jackson.databind.ObjectMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

@Configuration
public class RuleLoader {

    @Bean
    public RuleConfig ruleConfig(ObjectMapper objectMapper) throws IOException {
        ClassPathResource resource = new ClassPathResource("rule-config.json");
        return objectMapper.readValue(resource.getInputStream(), RuleConfig.class);
    }
}
