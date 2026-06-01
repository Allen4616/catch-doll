package com.catchdoll.server.security;

import com.catchdoll.server.enums.UserRole;

import java.io.Serializable;
import java.util.List;

public class CurrentUser implements Serializable {

    private final Long id;
    private final String username;
    private final Integer userType;
    private final List<String> authorities;

    public CurrentUser(Long id, String username, Integer userType, List<String> authorities) {
        this.id = id;
        this.username = username;
        this.userType = userType;
        this.authorities = authorities;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Integer getUserType() {
        return userType;
    }

    public List<String> getAuthorities() {
        return authorities;
    }

    public boolean isAdmin() {
        return UserRole.ADMIN.getCode().equals(userType);
    }

    public boolean isMerchant() {
        return UserRole.MERCHANT.getCode().equals(userType);
    }

    public boolean isInspector() {
        return UserRole.INSPECTOR.getCode().equals(userType);
    }
}
