package com.ecommerce.exception;

import java.util.*;
import java.util.stream.Collectors;

public class BadCredentialsException extends RuntimeException {
    public BadCredentialsException(String message) {
        super(message);
        }

    }

