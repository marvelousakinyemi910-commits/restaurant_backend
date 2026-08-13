package com.semicolon.restaurant.exception;

/**
 * Used for business-rule violations, e.g. ordering an inactive item,
 * placing an order at an inactive branch, or an invalid status transition.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
