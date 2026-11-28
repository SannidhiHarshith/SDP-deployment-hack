package com.klef.soa.sdp.service;

import com.klef.soa.sdp.dto.RegisterRequest;
import com.klef.soa.sdp.dto.UpdateUserRequest;
import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.dto.LoginRequest;

import java.util.List;

public interface UserService {
    UserResponse register(RegisterRequest request);
    String login(LoginRequest request);
    List<UserResponse> displayAll();
    UserResponse displayById(Long id);
    UserResponse getProfile(String email);
    UserResponse updateUser(Long id, UpdateUserRequest request, String currentEmail);
    void deleteUser(Long id);
}
