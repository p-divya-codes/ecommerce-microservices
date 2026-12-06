package com.ecommerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CartEmptyException.class)
    public ResponseEntity<String> handleCartEmptyException
            (CartEmptyException cartEmptyException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(cartEmptyException.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<String> handleInsufficientStockException
            (InsufficientStockException insufficientStockException){

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(insufficientStockException.getMessage());
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<String> handleOrderNotFoundException
            (OrderNotFoundException orderNotFoundException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(orderNotFoundException.getMessage());
    }

    @ExceptionHandler(OrderCannotBeCancelledException.class)
    public ResponseEntity<String> handleOrderCannotBeCancelledException
            (OrderCannotBeCancelledException orderCannotBeCancelledException){

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(orderCannotBeCancelledException.getMessage());
    }

    @ExceptionHandler(InvalidOrderStatusException.class)
    public ResponseEntity<String> handleInvalidOrderStatusException
            (InvalidOrderStatusException invalidOrderStatusException){

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(invalidOrderStatusException.getMessage());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<String> handleProductNotFoundException
            (ProductNotFoundException productNotFoundException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(productNotFoundException.getMessage());
    }

    @ExceptionHandler(UnauthorizedOrderAccessException.class)
    public ResponseEntity<String> handleUnauthorizedOrderAccessException
            (UnauthorizedOrderAccessException unauthorizedOrderAccessException){

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(unauthorizedOrderAccessException.getMessage());
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<String> handleCartNotFoundException
            (CartNotFoundException cartNotFoundException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(cartNotFoundException.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFoundException
            (UserNotFoundException userNotFoundException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(userNotFoundException.getMessage());
    }

}
