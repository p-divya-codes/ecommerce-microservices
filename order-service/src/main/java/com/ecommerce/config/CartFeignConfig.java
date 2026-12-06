package com.ecommerce.config;

import com.ecommerce.exception.CartNotFoundException;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CartFeignConfig {

    @Bean
    public ErrorDecoder cartErrorDecoder() {

        return (methodKey, response) -> {

            if (response.status() == 404) {
                return new CartNotFoundException("Cart not found");
            }

            return new ErrorDecoder.Default()
                    .decode(methodKey, response);
        };
    }
}