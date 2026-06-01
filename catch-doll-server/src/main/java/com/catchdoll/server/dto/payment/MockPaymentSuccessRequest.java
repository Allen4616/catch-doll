package com.catchdoll.server.dto.payment;

public class MockPaymentSuccessRequest {
    private Long orderId;
    private Integer payType;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }
}
