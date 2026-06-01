package com.catchdoll.server.dto.order;

import java.util.List;

public class OrderCreateRequest {
    private OrderAddressRequest address;
    private List<OrderCreateItemRequest> items;
    private List<Long> cartItemIds;
    private String remark;
    private Long userCouponId;
    private Integer payType = 1;
    private Integer buyerUserType = 1;
    private Integer enterpriseInvoiceFlag = 0;

    public OrderAddressRequest getAddress() {
        return address;
    }

    public void setAddress(OrderAddressRequest address) {
        this.address = address;
    }

    public List<OrderCreateItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderCreateItemRequest> items) {
        this.items = items;
    }

    public List<Long> getCartItemIds() {
        return cartItemIds;
    }

    public void setCartItemIds(List<Long> cartItemIds) {
        this.cartItemIds = cartItemIds;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getUserCouponId() {
        return userCouponId;
    }

    public void setUserCouponId(Long userCouponId) {
        this.userCouponId = userCouponId;
    }

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public Integer getBuyerUserType() {
        return buyerUserType;
    }

    public void setBuyerUserType(Integer buyerUserType) {
        this.buyerUserType = buyerUserType;
    }

    public Integer getEnterpriseInvoiceFlag() {
        return enterpriseInvoiceFlag;
    }

    public void setEnterpriseInvoiceFlag(Integer enterpriseInvoiceFlag) {
        this.enterpriseInvoiceFlag = enterpriseInvoiceFlag;
    }
}
