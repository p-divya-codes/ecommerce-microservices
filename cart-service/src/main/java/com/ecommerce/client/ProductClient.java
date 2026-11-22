package com.ecommerce.client;

import com.ecommerce.dto.ProductLookupResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/products/{id}")
    ProductLookupResponse getProductById(@PathVariable("id") Long id);
}
