package com.ecommerce.config;

import com.ecommerce.exception.UserNotFoundException;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserFeignConfig {

    @Bean
    public ErrorDecoder userErrorDecoder() {

        return (methodKey, response) -> {

            if (response.status() == 404) {
                return new UserNotFoundException("User not found");
            }

            return new ErrorDecoder.Default()
                    .decode(methodKey, response);
        };
    }
}