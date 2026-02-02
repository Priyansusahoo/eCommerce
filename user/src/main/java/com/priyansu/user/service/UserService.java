package com.priyansu.user.service;

import com.priyansu.user.model.dto.LoginRequest;
import com.priyansu.user.model.dto.RegisterRequest;
import com.priyansu.user.model.dto.UserResponse;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

public interface UserService {

    UserResponse register(RegisterRequest request);

    String login(LoginRequest request);

    UserResponse getUserProfile(String userId);
}
