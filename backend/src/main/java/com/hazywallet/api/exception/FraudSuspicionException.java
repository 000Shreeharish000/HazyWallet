package com.hazywallet.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class FraudSuspicionException extends RuntimeException {
    public FraudSuspicionException(String message) {
        super(message);
    }
}
