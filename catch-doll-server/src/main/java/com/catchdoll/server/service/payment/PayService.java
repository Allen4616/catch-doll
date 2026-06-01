package com.catchdoll.server.service.payment;

import com.catchdoll.server.dto.payment.PaymentCallbackRequest;
import com.catchdoll.server.entity.Order;

public interface PayService {

    PayResult createPayOrder(Order order, String description);

    boolean queryPayStatus(String payNo);

    boolean verifyCallback(PaymentCallbackRequest request);
}
