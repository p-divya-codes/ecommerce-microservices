package com.ecommerce.exception;

public class UserAddressAccessDeniedException extends RuntimeException {
    public UserAddressAccessDeniedException(String message) {
        super(message);
    }
}
