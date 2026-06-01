package com.catchdoll.server.dto.order;

import java.math.BigDecimal;

public class FreightConfirmRequest {
    private BigDecimal freightAmount;
    private String remark;

    public BigDecimal getFreightAmount() {
        return freightAmount;
    }

    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
