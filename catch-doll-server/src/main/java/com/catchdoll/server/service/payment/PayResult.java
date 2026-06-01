package com.catchdoll.server.service.payment;

/**
 * 支付结果。
 */
public class PayResult {
    private boolean success;
    private String message;
    private String payNo;
    private String prepayId;
    private String payParams;
    private Long orderId;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPayNo() {
        return payNo;
    }

    public void setPayNo(String payNo) {
        this.payNo = payNo;
    }

    public String getPrepayId() {
        return prepayId;
    }

    public void setPrepayId(String prepayId) {
        this.prepayId = prepayId;
    }

    public String getPayParams() {
        return payParams;
    }

    public void setPayParams(String payParams) {
        this.payParams = payParams;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public static PayResult success(String payNo, String message) {
        PayResult result = new PayResult();
        result.setSuccess(true);
        result.setPayNo(payNo);
        result.setMessage(message);
        return result;
    }

    public static PayResult success(String payNo, String prepayId, String payParams, Long orderId) {
        PayResult result = new PayResult();
        result.setSuccess(true);
        result.setPayNo(payNo);
        result.setPrepayId(prepayId);
        result.setPayParams(payParams);
        result.setOrderId(orderId);
        return result;
    }

    public static PayResult fail(String message) {
        PayResult result = new PayResult();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }
}
