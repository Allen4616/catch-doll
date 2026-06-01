package com.catchdoll.server.service.payment;

import com.catchdoll.server.entity.Order;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class WechatPayServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void createPayOrderReturnsMiniProgramRequestPaymentParamsWithSignature() throws Exception {
        WechatPayServiceImpl service = new WechatPayServiceImpl();
        ReflectionTestUtils.setField(service, "appId", "wx-test-app");
        ReflectionTestUtils.setField(service, "apiKey", "test-api-key");

        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("CD202605200001");
        order.setPayAmount(new BigDecimal("128.00"));

        PayResult result = service.createPayOrder(order, "抓娃娃商城订单CD202605200001");

        assertThat(result.isSuccess()).isTrue();
        Map<String, String> payParams = objectMapper.readValue(
            result.getPayParams(),
            new TypeReference<Map<String, String>>() {}
        );
        assertThat(payParams)
            .containsKeys("appId", "timeStamp", "nonceStr", "package", "signType", "paySign");
        assertThat(payParams.get("paySign")).isNotBlank();
        assertThat(payParams.get("package")).startsWith("prepay_id=");
    }
}
