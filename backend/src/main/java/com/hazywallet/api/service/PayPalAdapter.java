package com.hazywallet.api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class PayPalAdapter implements PaymentGatewayAdapter {

    private static final Logger logger = LoggerFactory.getLogger(PayPalAdapter.class);

    @Override
    public boolean processExternalPayment(String paypalEmail, BigDecimal amount) {
        logger.info("Routing payment of {} through PayPal Gateway for user account: {}", amount, paypalEmail);
        // Simulating paypal API call success
        return true;
    }

    @Override
    public String getGatewayName() {
        return "PAYPAL";
    }
}
