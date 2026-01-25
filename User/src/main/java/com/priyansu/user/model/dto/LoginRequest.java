package com.priyansu.user.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class LoginRequest {

    private String email;

    private String password;

}
