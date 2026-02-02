package com.priyansu.user.model.dto;

import com.priyansu.user.model.entity.embedded.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter @Setter
public class UserResponse {

    private String id;

    private String firstName;

    private String email;

    private String lastName;

    private List<AddressResponse> addresses;

    private boolean enabled;

    private Set<Role> roles;

}
