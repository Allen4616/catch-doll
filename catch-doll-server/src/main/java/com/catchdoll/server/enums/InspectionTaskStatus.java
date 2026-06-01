package com.catchdoll.server.enums;

public enum InspectionTaskStatus {
    PENDING_ACCEPT(0, "待接单"),
    ACCEPTED(1, "已接单"),
    SCHEDULED(2, "已预约"),
    INSPECTING(3, "验机中"),
    FINISHED(4, "已完成"),
    CANCELLED(5, "已取消");

    private final Integer code;
    private final String text;

    InspectionTaskStatus(Integer code, String text) {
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
