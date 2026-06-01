package com.catchdoll.server.service;

import com.catchdoll.server.dto.payment.MockPaymentSuccessRequest;
import com.catchdoll.server.dto.payment.PaymentCallbackRequest;
import com.catchdoll.server.dto.payment.PaymentCreateRequest;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.enums.PaymentType;
import com.catchdoll.server.service.payment.PayResult;
import com.catchdoll.server.service.payment.PayService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class PaymentApplicationService {

    private final OrderService orderService;
    private final PayService wechatPayService;
    private final PayService alipayService;
    private final AuthService authService;

    @Value("${payment.mock-enabled:false}")
    private boolean mockEnabled;

    public PaymentApplicationService(
        OrderService orderService,
        @Qualifier("wechatPayService") PayService wechatPayService,
        @Qualifier("alipayService") PayService alipayService,
        AuthService authService
    ) {
        this.orderService = orderService;
        this.wechatPayService = wechatPayService;
        this.alipayService = alipayService;
        this.authService = authService;
    }

    public Map<String, Object> createPayment(PaymentCreateRequest request, PaymentType paymentType) {
        Order order = orderService.getById(request.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        authService.assertOrderAccess(order);
        if (!Objects.equals(order.getOrderStatus(), 0)) {
            throw new IllegalStateException("订单状态不正确");
        }

        PayService payService = selectService(paymentType);
        PayResult result = payService.createPayOrder(order, "抓娃娃商城订单-" + order.getOrderNo());
        if (!result.isSuccess()) {
            throw new IllegalStateException(result.getMessage());
        }

        Map<String, Object> data = new HashMap<>();
        data.put("payNo", result.getPayNo());
        data.put("prepayId", result.getPrepayId());
        data.put("payParams", result.getPayParams());
        data.put("orderId", order.getId());
        data.put("mockPayment", mockEnabled);
        data.put("paymentMode", mockEnabled ? "MOCK" : paymentType.name());
        return data;
    }

    public String handleCallback(PaymentType paymentType, PaymentCallbackRequest request) {
        PayService payService = selectService(paymentType);
        if (!payService.verifyCallback(request)) {
            throw new IllegalArgumentException("支付回调验签失败");
        }
        if (!"SUCCESS".equalsIgnoreCase(request.getStatus())) {
            throw new IllegalStateException("支付回调状态非法");
        }
        orderService.markOrderPaidByOrderNo(request.getOutTradeNo(), paymentType, request.getAmount());
        return "OK";
    }

    public void mockSuccess(MockPaymentSuccessRequest request) {
        if (!mockEnabled) {
            throw new IllegalStateException("Mock 支付已禁用");
        }
        authService.requireAdmin();
        Order order = orderService.getById(request.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        orderService.markOrderPaidByOrderNo(order.getOrderNo(), PaymentType.fromCode(request.getPayType()), null);
    }

    private PayService selectService(PaymentType paymentType) {
        return paymentType == PaymentType.WECHAT ? wechatPayService : alipayService;
    }
}
