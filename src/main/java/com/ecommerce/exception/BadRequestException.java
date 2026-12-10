package com.ecommerce.exception;

/**
 * Exception thrown when a client request violates a business rule (e.g., empty cart, insufficient stock).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
