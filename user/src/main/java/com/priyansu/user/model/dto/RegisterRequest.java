package com.priyansu.user.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RegisterRequest {

    private String password;

    private String email;

    private String firstName;

    private String lastName;

}
