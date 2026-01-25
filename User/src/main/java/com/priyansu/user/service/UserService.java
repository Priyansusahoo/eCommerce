package com.priyansu.user.service;

import com.priyansu.user.model.dto.LoginRequest;
import com.priyansu.user.model.dto.RegisterRequest;
import com.priyansu.user.model.dto.UserResponse;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public interface UserService {

    default CompletableFuture<UserResponse> register(RegisterRequest request){return CompletableFuture.completedFuture(new UserResponse());}

    default CompletableFuture<String> login(LoginRequest request) { return CompletableFuture.completedFuture(null);}

    default UserResponse getUserProfile(Long userId) {return new UserResponse();}

}
