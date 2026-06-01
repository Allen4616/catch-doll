package com.catchdoll.server.enums;

public enum OrderOperatorType {
    USER(1),
    MERCHANT(2),
    SYSTEM(3);

    private final Integer code;

    OrderOperatorType(Integer code) {
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
