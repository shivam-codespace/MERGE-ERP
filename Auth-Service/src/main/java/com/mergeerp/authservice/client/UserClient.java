package com.mergeerp.authservice.client;

import com.mergeerp.authservice.client.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${services.user.url}", fallback = UserClientFallback.class)
public interface UserClient {
    
    @GetMapping("/users/email/{email}")
    UserResponse getByEmail(@PathVariable("email") String email);
}
