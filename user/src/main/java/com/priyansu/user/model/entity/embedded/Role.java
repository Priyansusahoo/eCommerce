package com.priyansu.user.model.entity.embedded;

import java.util.Set;
import org.springframework.security.core.GrantedAuthority;

public enum Role implements GrantedAuthority {
    ROLE_USER(Set.of(Scope.SCOPE_READ)),
    ROLE_ADMIN(Set.of(Scope.SCOPE_WRITE,  Scope.SCOPE_READ));
//    ROLE_MODERATOR,
//    ROLE_VENDOR,
//    ROLE_SUPPORT,
//    ROLE_ANALYST,
//    ROLE_GUEST;

    private Set<Scope> scopes;

    private Role(Set<Scope> scopes) {
        this.scopes = scopes;
    }

    public Set<Scope> getScopes() {
        return scopes;
    }

    @Override
    public String getAuthority() {
        return name();
    }
}
