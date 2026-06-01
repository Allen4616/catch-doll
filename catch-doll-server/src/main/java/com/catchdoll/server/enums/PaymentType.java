package com.catchdoll.server.enums;

public enum PaymentType {
    WECHAT(1, "wechat"),
    ALIPAY(2, "alipay"),
    PUBLIC_TRANSFER(3, "public_transfer");

    private final Integer code;
    private final String channel;

    PaymentType(Integer code, String channel) {
        this.code = code;
        this.channel = channel;
    }

    public Integer getCode() {
        return code;
    }

    public String getChannel() {
        return channel;
    }

    public static PaymentType fromCode(Integer code) {
        for (PaymentType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知支付方式: " + code);
    }

    public static PaymentType fromChannel(String channel) {
        for (PaymentType type : values()) {
            if (type.channel.equalsIgnoreCase(channel)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知支付渠道: " + channel);
    }
}
