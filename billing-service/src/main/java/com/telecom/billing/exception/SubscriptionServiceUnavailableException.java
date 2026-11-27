package com.telecom.billing.exception;

public class SubscriptionServiceUnavailableException extends RuntimeException {

    public SubscriptionServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}