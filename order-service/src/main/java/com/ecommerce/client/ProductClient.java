package com.ecommerce.client;

import com.ecommerce.config.ProductFeignConfig;
import com.ecommerce.dto.ProductLookupResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service",
        configuration = ProductFeignConfig.class)

public interface ProductClient {

    @GetMapping("/products/{id}")
    ProductLookupResponse getProductById(@PathVariable("id") Long id);

    @PatchMapping("/products/{id}/stock")
    ProductLookupResponse updateStock(@PathVariable Long id, @RequestParam Integer quantity);

    @PatchMapping("/products/{id}/restock")
    ProductLookupResponse restockProduct(@PathVariable Long id, @RequestParam Integer quantity);
}
