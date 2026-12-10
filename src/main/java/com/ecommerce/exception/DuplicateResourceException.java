package com.ecommerce.exception;

/**
 * Exception thrown when attempting to create a resource that violates uniqueness (e.g., duplicate email or category name).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
