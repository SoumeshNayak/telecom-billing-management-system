package com.telecom.billing.exception;

public class PlanServiceUnavailableException extends RuntimeException {

    public PlanServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}