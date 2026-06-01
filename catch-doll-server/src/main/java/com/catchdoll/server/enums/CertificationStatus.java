package com.catchdoll.server.enums;

public enum CertificationStatus {
    PENDING_ASSIGN(0, "待分配"),
    PENDING_INSPECTION(1, "待验机"),
    PENDING_AUDIT(2, "待审核"),
    APPROVED(3, "已通过"),
    REJECTED(4, "已拒绝");

    private final Integer code;
    private final String text;

    CertificationStatus(Integer code, String text) {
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
