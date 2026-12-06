package com.ecommerce.client;

import com.ecommerce.config.UserFeignConfig;
import com.ecommerce.dto.UserLookupResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service",
             configuration = UserFeignConfig.class)
public interface UserClient {

    @GetMapping("/users/email/{email}")
    UserLookupResponse getUserByEmail (@PathVariable("email") String email);
}
