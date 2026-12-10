package com.ecommerce.exception;

/**
 * Exception thrown when a requested resource (e.g., Product) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
