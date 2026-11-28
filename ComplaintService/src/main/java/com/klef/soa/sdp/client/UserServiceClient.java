package com.klef.soa.sdp.client;

import com.klef.soa.sdp.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "USERSERVICE")
public interface UserServiceClient {

    @GetMapping("/user/profile")
    UserResponse getProfile(@RequestHeader("Authorization") String authorization);
}
