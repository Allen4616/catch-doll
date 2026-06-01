package com.catchdoll.server.service.payment;

import com.catchdoll.server.dto.payment.PaymentCallbackRequest;
import com.catchdoll.server.entity.Order;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service("alipayService")
public class AlipayServiceImpl implements PayService {

    private static final Logger log = LoggerFactory.getLogger(AlipayServiceImpl.class);

    @Value("${payment.alipay.app-id:2021001234567890}")
    private String appId;

    @Value("${payment.alipay.public-key:your-public-key}")
    private String publicKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public PayResult createPayOrder(Order order, String description) {
        try {
            String payNo = order.getOrderNo();
            Map<String, String> payParams = new HashMap<>();
            payParams.put("app_id", appId);
            payParams.put(
                "biz_content",
                "{\"out_trade_no\":\"" + payNo + "\",\"total_amount\":\"" + order.getPayAmount() + "\",\"subject\":\"" + description + "\"}"
            );
            payParams.put("method", "alipay.trade.app.pay");
            payParams.put("format", "JSON");
            payParams.put("charset", "utf-8");
            payParams.put("sign_type", "HMAC-SHA256");
            payParams.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            String payParamsJson = objectMapper.writeValueAsString(payParams);
            log.info("创建支付宝支付订单: orderId={}, payNo={}", order.getId(), payNo);
            return PayResult.success(payNo, payNo, payParamsJson, order.getId());
        } catch (Exception e) {
            log.error("创建支付宝支付订单失败", e);
            return PayResult.fail("创建支付订单失败: " + e.getMessage());
        }
    }

    @Override
    public boolean queryPayStatus(String payNo) {
        log.info("查询支付宝支付状态: payNo={}", payNo);
        return true;
    }

    @Override
    public boolean verifyCallback(PaymentCallbackRequest request) {
        return PaymentSignatureSupport.matches(request, publicKey);
    }
}
