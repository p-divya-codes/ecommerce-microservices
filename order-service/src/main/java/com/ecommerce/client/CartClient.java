package com.ecommerce.client;

import com.ecommerce.config.CartFeignConfig;
import com.ecommerce.config.ProductFeignConfig;
import com.ecommerce.dto.CartLookupResponse;
import com.ecommerce.dto.UserLookupResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "cart-service",
        configuration = CartFeignConfig.class)
public interface CartClient {

    @GetMapping("/cart/items")
    CartLookupResponse getCartItems(@RequestHeader("Authorization") String token);

    @DeleteMapping("/cart")
    void clearCart(@RequestHeader("Authorization") String token);
}
