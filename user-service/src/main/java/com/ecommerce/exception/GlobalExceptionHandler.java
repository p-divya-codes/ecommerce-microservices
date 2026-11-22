package com.ecommerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<String> handleUserAlreadyExists
            (UserAlreadyExistsException userAlreadyExistsException){

        return ResponseEntity.status(HttpStatus.CONFLICT).body(userAlreadyExistsException.getMessage());

    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound
            (UserNotFoundException userNotFoundException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(userNotFoundException.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<String> handleBadCredentials
            (BadCredentialsException badCredentialsException){

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(badCredentialsException.getMessage());
    }

    @ExceptionHandler(UserAddressAccessDeniedException.class)
    public ResponseEntity<String> handleUserAddressAccessDenied
            (UserAddressAccessDeniedException userAddressAccessDeniedException){

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(userAddressAccessDeniedException.getMessage());
    }

    @ExceptionHandler(AddressNotFoundException.class)
    public ResponseEntity<String> handleAddressNotFound
            (AddressNotFoundException addressNotFoundException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(addressNotFoundException.getMessage());
    }

}
