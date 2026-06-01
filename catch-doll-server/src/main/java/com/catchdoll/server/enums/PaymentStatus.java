package com.catchdoll.server.enums;

public enum PaymentStatus {
    PENDING(0, "待支付"),
    PAYING(1, "支付中"),
    PAID(2, "已支付"),
    CLOSED(3, "已关闭"),
    FAILED(4, "支付失败"),
    PENDING_AUDIT(5, "待审核"),
    REJECTED(6, "已拒绝");

    private final Integer code;
    private final String text;

    PaymentStatus(Integer code, String text) {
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
