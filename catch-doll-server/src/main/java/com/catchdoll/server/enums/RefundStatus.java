package com.catchdoll.server.enums;

public enum RefundStatus {
    PENDING(0, "待商家处理"),
    MERCHANT_AGREED(1, "商家已同意"),
    MERCHANT_REJECTED(2, "商家已拒绝"),
    CANCELLED(3, "用户已撤销"),
    ARBITRATING(4, "平台仲裁中"),
    REFUNDED(5, "已退款"),
    ADMIN_REJECTED(6, "平台已拒绝");

    private final Integer code;
    private final String text;

    RefundStatus(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public Integer getCode() {
        return code;
    }

    public String getText() {
        return text;
    }
}
