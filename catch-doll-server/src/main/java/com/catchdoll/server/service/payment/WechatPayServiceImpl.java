package com.catchdoll.server.service.payment;

import com.catchdoll.server.dto.payment.PaymentCallbackRequest;
import com.catchdoll.server.entity.Order;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service("wechatPayService")
public class WechatPayServiceImpl implements PayService {

    private static final Logger log = LoggerFactory.getLogger(WechatPayServiceImpl.class);

    @Value("${payment.wechat.app-id:wx1234567890}")
    private String appId;

    @Value("${payment.wechat.api-key:your-api-key}")
    private String apiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public PayResult createPayOrder(Order order, String description) {
        try {
            String payNo = order.getOrderNo();
            String prepayId = "prepay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);

            Map<String, String> payParams = new HashMap<>();
            payParams.put("appId", appId);
            payParams.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
            payParams.put("nonceStr", UUID.randomUUID().toString().replace("-", "").substring(0, 16));
            payParams.put("package", "prepay_id=" + prepayId);
            payParams.put("signType", "HMAC-SHA256");
            payParams.put("paySign", buildPaySign(payParams));

            String payParamsJson = objectMapper.writeValueAsString(payParams);
            log.info("创建微信支付订单: orderId={}, payNo={}", order.getId(), payNo);
            return PayResult.success(payNo, prepayId, payParamsJson, order.getId());
        } catch (Exception e) {
            log.error("创建微信支付订单失败", e);
            return PayResult.fail("创建支付订单失败: " + e.getMessage());
        }
    }

    @Override
    public boolean queryPayStatus(String payNo) {
        log.info("查询微信支付状态: payNo={}", payNo);
        return true;
    }

    @Override
    public boolean verifyCallback(PaymentCallbackRequest request) {
        return PaymentSignatureSupport.matches(request, apiKey);
    }

    private String buildPaySign(Map<String, String> payParams) {
        String payload = String.join(
            "|",
            payParams.getOrDefault("appId", ""),
            payParams.getOrDefault("timeStamp", ""),
            payParams.getOrDefault("nonceStr", ""),
            payParams.getOrDefault("package", ""),
            payParams.getOrDefault("signType", "")
        );
        return PaymentSignatureSupport.sign(payload, apiKey);
    }
}
