
package com.ecommerce.config;

import com.ecommerce.exception.ProductNotFoundException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProductFeignConfig {

    @Bean
    public ErrorDecoder productErrorDecoder() {

        return (methodKey, response) -> {

            if (response.status() == 404) {
                return new ProductNotFoundException(
                        "Requested product was not found"
                );
            }

            return new ErrorDecoder.Default()
                    .decode(methodKey, response);
        };
    }
}
