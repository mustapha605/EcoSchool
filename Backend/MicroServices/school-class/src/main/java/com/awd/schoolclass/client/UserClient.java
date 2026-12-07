package com.awd.schoolclass.client;

import org.springframework.cloud.openfeign.FeignClient;
import com.awd.schoolclass.config.UserClientConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", path = "/api/users", configuration = UserClientConfig.class)
public interface UserClient {
    @GetMapping("/{id}")
    UserResponse getUser(@PathVariable("id") String id);
}
