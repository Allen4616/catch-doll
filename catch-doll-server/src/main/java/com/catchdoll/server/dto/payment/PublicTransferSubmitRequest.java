package com.catchdoll.server.dto.payment;

import java.math.BigDecimal;

public class PublicTransferSubmitRequest {
    private Long orderId;
    private BigDecimal transferAmount;
    private String voucherUrl;
    private String voucherRemark;
    private String bankName;
    private String bankAccount;
    private String transferSerialNo;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(BigDecimal transferAmount) {
        this.transferAmount = transferAmount;
    }

    public String getVoucherUrl() {
        return voucherUrl;
    }

    public void setVoucherUrl(String voucherUrl) {
        this.voucherUrl = voucherUrl;
    }

    public String getVoucherRemark() {
        return voucherRemark;
    }

    public void setVoucherRemark(String voucherRemark) {
        this.voucherRemark = voucherRemark;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public String getTransferSerialNo() {
        return transferSerialNo;
    }

    public void setTransferSerialNo(String transferSerialNo) {
        this.transferSerialNo = transferSerialNo;
    }
}
