// src/main/java/com/baro/webnhac_api/common/otp/OtpService.java
package com.baro.webnhac_api.common.otp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Lưu OTP tạm trong memory (đủ dùng cho demo 1 instance).
 * Khi deploy nhiều instance / production thật, nên đổi sang lưu Redis.
 */
@Service
public class OtpService {

    @Value("${app.otp.expiration-minutes}")
    private long expirationMinutes;

    private final ConcurrentHashMap<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    private record OtpEntry(String code, long expireAtMillis) {}

    public String generateOtp(String key) {
        String code = String.valueOf(100000 + new SecureRandom().nextInt(900000)); // 6 số
        long expireAt = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(expirationMinutes);
        otpStore.put(key, new OtpEntry(code, expireAt));
        return code;
    }

    /**
     * Kiểm tra OTP đúng/còn hạn hay không nhưng KHÔNG xóa khỏi store.
     * Dùng cho bước /auth/verify-otp (chỉ xác nhận, chưa đổi mật khẩu).
     */
    public boolean peekOtp(String key, String code) {
        OtpEntry entry = otpStore.get(key);
        if (entry == null) return false;
        if (System.currentTimeMillis() > entry.expireAtMillis()) {
            otpStore.remove(key);
            return false;
        }
        return entry.code().equals(code);
    }

    /**
     * Kiểm tra OTP và xóa khỏi store nếu đúng (dùng 1 lần).
     * Dùng cho bước /auth/reset-password (bước thật sự tiêu mã OTP).
     */
    public boolean verifyOtp(String key, String code) {
        OtpEntry entry = otpStore.get(key);
        if (entry == null) return false;
        if (System.currentTimeMillis() > entry.expireAtMillis()) {
            otpStore.remove(key);
            return false;
        }
        boolean matched = entry.code().equals(code);
        if (matched) otpStore.remove(key); // dùng 1 lần
        return matched;
    }
}