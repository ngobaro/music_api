package com.baro.webnhac_api.module.payment.service;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

@Component
public class VnpaySignatureUtil {

    /**
     * Tạo chữ ký HMAC SHA512 từ map params theo chuẩn VNPay.
     * Params được sort theo key alphabet trước khi ký.
     */
    public String hashAllFields(Map<String, String> fields, String secretKey) {
        TreeMap<String, String> sortedFields = new TreeMap<>(fields);

        StringBuilder hashData = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedFields.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                if (!hashData.isEmpty()) hashData.append("&");
                hashData.append(entry.getKey()).append("=").append(entry.getValue());
            }
        }

        return hmacSHA512(secretKey, hashData.toString());
    }

    private String hmacSHA512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac.init(secretKeySpec);
            byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi ký HMAC SHA512", e);
        }
    }
}