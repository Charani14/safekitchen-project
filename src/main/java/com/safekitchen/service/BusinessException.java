package com.safekitchen.service;

// Our own error for business rules (example: CLOSED hotel, duplicate log)
public class BusinessException extends RuntimeException {

    // Message is shown to the user
    public BusinessException(String message) {
        super(message);
    }
}
