package com.catchdoll.server.enums;

public enum OrderStatus {
    PENDING_PAYMENT(0),
    PENDING_SHIPMENT(1),
    PENDING_RECEIPT(2),
    COMPLETED(3),
    CANCELLED(4),
    REFUNDING(5),
    REFUNDED(6),
    PENDING_FREIGHT_CONFIRM(7),
    PENDING_COLLECTION_CONFIRM(8);

    private final Integer code;

    OrderStatus(Integer code) {
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    public static OrderStatus fromCode(Integer code) {
        for (OrderStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知订单状态: " + code);
    }
}
