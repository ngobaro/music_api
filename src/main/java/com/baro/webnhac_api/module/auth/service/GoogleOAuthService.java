package com.baro.webnhac_api.module.auth.service;

import com.baro.webnhac_api.common.jwt.JwtService;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.module.auth.dto.TokenResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NhaCungCapXacThuc;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleOAuthService {

    @Value("${app.google.client-id}")
    private String clientId;

    private final NguoiDungRepository nguoiDungRepository;
    private final JwtService jwtService;
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Xác thực Google ID Token gửi từ FE (Google One Tap / Sign In button).
     * FE dùng Google JS SDK lấy id_token rồi gửi về BE xác minh.
     * Không cần redirect URL — tất cả xử lý ở phía FE trước.
     */
    @Transactional
    public TokenResponse loginWithGoogleToken(String idToken) {
        // Gọi Google tokeninfo API để xác minh token
        String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;

        Map<String, String> googleInfo;
        try {
            googleInfo = restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Google token không hợp lệ");
        }

        if (googleInfo == null || !clientId.equals(googleInfo.get("aud"))) {
            throw new RuntimeException("Google token không khớp với client_id của app");
        }

        String googleSub = googleInfo.get("sub");
        String email = googleInfo.get("email");
        String hoTen = googleInfo.getOrDefault("name", email);
        String anhDaiDien = googleInfo.get("picture");

        // Tìm user theo Google sub (đã đăng nhập Google trước đây)
        Optional<NguoiDung> existingUser = nguoiDungRepository.findByEmail(email);
        NguoiDung nguoiDung;

        if (existingUser.isPresent()) {
            nguoiDung = existingUser.get();
        } else {
            // Tạo user mới từ Google
            nguoiDung = NguoiDung.builder()
                    .hoTen(hoTen)
                    .email(email)
                    .anhDaiDien(anhDaiDien)
                    .vaiTro(Role.USER)
                    .daXacThuc(true)  // Google đã xác thực email rồi
                    .build();
            nguoiDungRepository.save(nguoiDung);
        }

        String accessToken = jwtService.generateAccessToken(
                nguoiDung.getId(), nguoiDung.getEmail(), nguoiDung.getVaiTro().name());
        String refreshToken = jwtService.generateRefreshToken(nguoiDung.getId());

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }
}