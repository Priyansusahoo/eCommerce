package com.priyansu.user.model.dto;

import lombok.Builder;
import lombok.Getter;

@Builder @Getter
public class AuthResponse {
    private String token;
    private String type;
}
