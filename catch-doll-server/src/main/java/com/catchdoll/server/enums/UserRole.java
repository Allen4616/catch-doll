package com.catchdoll.server.enums;

public enum UserRole {
    BUYER(1),
    MERCHANT(2),
    ADMIN(3),
    ENTERPRISE(4),
    INSPECTOR(5);

    private final Integer code;

    UserRole(Integer code) {
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    public static UserRole fromCode(Integer code) {
        for (UserRole role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知用户角色: " + code);
    }
}
