package com.ecommerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<String> handleProductNotFoundException(
            ProductNotFoundException productNotFoundException) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(productNotFoundException.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<String> handleInsufficientStockException(
            InsufficientStockException insufficientStockException) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(insufficientStockException.getMessage());
    }

    @ExceptionHandler(InvalidRestockQuantityException.class)
    public ResponseEntity<String> handleInvalidRestockQuantityException(
            InvalidRestockQuantityException invalidRestockQuantityException) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(invalidRestockQuantityException.getMessage());
    }
}
