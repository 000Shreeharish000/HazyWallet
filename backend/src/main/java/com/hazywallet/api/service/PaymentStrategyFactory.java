package com.hazywallet.api.service;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class PaymentStrategyFactory {

    private final Map<String, PaymentStrategy> paymentStrategies;

    public PaymentStrategyFactory(Map<String, PaymentStrategy> paymentStrategies) {
        this.paymentStrategies = paymentStrategies;
    }

    public PaymentStrategy getStrategy(String method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        
        String beanName = method.toUpperCase() + "_PAYMENT";
        PaymentStrategy strategy = paymentStrategies.get(beanName);
        
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + method + ". Available strategies are: " + paymentStrategies.keySet());
        }
        
        return strategy;
    }
}
