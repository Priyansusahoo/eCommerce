package com.priyansu.user.model.dto;

import com.priyansu.user.model.enums.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter @Setter
public class UserResponse {

    private Long id;

    private String firstName;

    private String email;

    private String lastName;

    private List<AddressResponse> addresses;

    private boolean enabled;

    private Set<Role> roles;

}
