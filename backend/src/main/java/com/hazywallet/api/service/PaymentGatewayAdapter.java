package com.hazywallet.api.service;

import java.math.BigDecimal;

public interface PaymentGatewayAdapter {
    boolean processExternalPayment(String cardOrAccountDetails, BigDecimal amount);
    String getGatewayName();
}
