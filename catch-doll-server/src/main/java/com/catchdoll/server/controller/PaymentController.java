package com.catchdoll.server.controller;

import com.catchdoll.server.common.Result;
import com.catchdoll.server.dto.payment.MockPaymentSuccessRequest;
import com.catchdoll.server.dto.payment.PaymentCallbackRequest;
import com.catchdoll.server.dto.payment.PaymentCreateRequest;
import com.catchdoll.server.enums.PaymentType;
import com.catchdoll.server.service.PaymentApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentApplicationService paymentApplicationService;

    @PostMapping("/wechat/create")
    public Result<Map<String, Object>> createWechatPay(@RequestBody PaymentCreateRequest request) {
        return Result.success(paymentApplicationService.createPayment(request, PaymentType.WECHAT));
    }

    @PostMapping("/alipay/create")
    public Result<Map<String, Object>> createAlipay(@RequestBody PaymentCreateRequest request) {
        return Result.success(paymentApplicationService.createPayment(request, PaymentType.ALIPAY));
    }

    @PostMapping("/callback/wechat")
    public Result<String> wechatCallback(@RequestBody PaymentCallbackRequest request) {
        log.info("微信支付回调: {}", request.getOutTradeNo());
        return Result.success(paymentApplicationService.handleCallback(PaymentType.WECHAT, request));
    }

    @PostMapping("/callback/alipay")
    public Result<String> alipayCallback(@RequestBody PaymentCallbackRequest request) {
        log.info("支付宝支付回调: {}", request.getOutTradeNo());
        return Result.success(paymentApplicationService.handleCallback(PaymentType.ALIPAY, request));
    }

    @PostMapping("/mock/success")
    public Result<?> mockPaySuccess(@RequestBody MockPaymentSuccessRequest request) {
        paymentApplicationService.mockSuccess(request);
        return Result.success();
    }
}
