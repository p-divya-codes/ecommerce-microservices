package com.ecommerce.exception;

public class InvalidRestockQuantityException extends RuntimeException {
    public InvalidRestockQuantityException(String message) {
        super(message);
    }
}
