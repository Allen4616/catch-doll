package com.catchdoll.server.security;

import com.catchdoll.server.enums.UserRole;

import java.util.ArrayList;
import java.util.List;

public final class AuthorityUtils {

    private AuthorityUtils() {
    }

    public static List<String> roleAuthorities(Integer userType) {
        List<String> authorities = new ArrayList<>();
        UserRole role = UserRole.fromCode(userType);
        authorities.add("ROLE_" + role.name());
        if (role == UserRole.ADMIN) {
            authorities.add("ROLE_MERCHANT");
            authorities.add("ROLE_BUYER");
        } else if (role == UserRole.MERCHANT) {
            authorities.add("ROLE_BUYER");
        }
        return authorities;
    }
}
