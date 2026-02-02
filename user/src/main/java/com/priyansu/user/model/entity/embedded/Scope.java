package com.priyansu.user.model.entity.embedded;

import org.springframework.security.core.GrantedAuthority;

public enum Scope implements GrantedAuthority {
    SCOPE_READ,
    SCOPE_WRITE;

    @Override
    public String getAuthority() {
        return name();
    }
}
