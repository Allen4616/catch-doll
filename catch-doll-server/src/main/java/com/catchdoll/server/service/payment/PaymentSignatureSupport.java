package com.catchdoll.server.service.payment;

import com.catchdoll.server.dto.payment.PaymentCallbackRequest;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

final class PaymentSignatureSupport {

    private PaymentSignatureSupport() {
    }

    static boolean matches(PaymentCallbackRequest request, String secret) {
        if (request == null || request.getSign() == null || request.getSign().isBlank()) {
            return false;
        }
        try {
            String payload = String.join(
                "|",
                safe(request.getOutTradeNo()),
                String.valueOf(request.getAmount() == null ? 0 : request.getAmount()),
                safe(request.getStatus())
            );
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expected = toHex(raw);
            return expected.equalsIgnoreCase(request.getSign());
        } catch (Exception ex) {
            return false;
        }
    }

    static String sign(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return toHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("支付签名生成失败", ex);
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte item : bytes) {
            builder.append(String.format("%02x", item));
        }
        return builder.toString();
    }
}
