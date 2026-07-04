package com.hazywallet.api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class StripeAdapter implements PaymentGatewayAdapter {

    private static final Logger logger = LoggerFactory.getLogger(StripeAdapter.class);

    @Override
    public boolean processExternalPayment(String cardDetails, BigDecimal amount) {
        logger.info("Routing payment of {} through Stripe Gateway using card info: [REDACTED]", amount);
        // Simulating stripe payment api call success
        return true;
    }

    @Override
    public String getGatewayName() {
        return "STRIPE";
    }
}
