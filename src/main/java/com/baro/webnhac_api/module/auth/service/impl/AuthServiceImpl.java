// src/main/java/com/baro/webnhac_api/module/auth/service/impl/AuthServiceImpl.java
package com.baro.webnhac_api.module.auth.service.impl;

import com.baro.webnhac_api.common.email.EmailService;
import com.baro.webnhac_api.common.jwt.JwtService;
import com.baro.webnhac_api.common.otp.OtpService;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.auth.dto.ChangePasswordRequest;
import com.baro.webnhac_api.module.auth.dto.ForgotPasswordRequest;
import com.baro.webnhac_api.module.auth.dto.LoginRequest;
import com.baro.webnhac_api.module.auth.dto.RegisterRequest;
import com.baro.webnhac_api.module.auth.dto.ResetPasswordRequest;
import com.baro.webnhac_api.module.auth.dto.TokenResponse;
import com.baro.webnhac_api.module.auth.dto.VerifyOtpRequest;
import com.baro.webnhac_api.module.auth.service.AuthService;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.mapper.UserMapper;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final OtpService otpService;
    private final EmailService emailService;

    @Override
    public TokenResponse register(RegisterRequest request) {

        boolean hasEmail = StringUtils.hasText(request.getEmail());
        boolean hasPhone = StringUtils.hasText(request.getSoDienThoai());

        if (!hasEmail && !hasPhone) {
            throw new AppException(ErrorCode.EMAIL_OR_PHONE_REQUIRED);
        }

        if (hasEmail && nguoiDungRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (hasPhone && nguoiDungRepository.existsBySoDienThoai(request.getSoDienThoai())) {
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        NguoiDung nguoiDung = NguoiDung.builder()
                .hoTen(request.getHoTen())
                .email(hasEmail ? request.getEmail() : null)
                .soDienThoai(hasPhone ? request.getSoDienThoai() : null)
                .matKhauHash(passwordEncoder.encode(request.getMatKhau()))
                .vaiTro(Role.USER)
                .build();

        nguoiDungRepository.save(nguoiDung);

        return buildTokenResponse(nguoiDung);
    }

    @Override
    public TokenResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getTenDangNhap(), request.getMatKhau())
        );

        NguoiDung nguoiDung = nguoiDungRepository
                .findByEmailOrSoDienThoai(request.getTenDangNhap(), request.getTenDangNhap())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        return buildTokenResponse(nguoiDung);
    }

    @Override
    public TokenResponse refreshToken(String refreshToken) {

        if (!jwtService.isTokenValid(refreshToken)) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }

        Long userId = jwtService.extractUserId(refreshToken);

        NguoiDung nguoiDung = nguoiDungRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return buildTokenResponse(nguoiDung);
    }

    @Override
    public UserResponse getCurrentUser() {
        NguoiDung nguoiDung = (NguoiDung) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userMapper.toUserResponse(nguoiDung);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String otpCode = otpService.generateOtp(nguoiDung.getEmail());
        emailService.sendOtpEmail(nguoiDung.getEmail(), otpCode);
    }

    @Override
    public void verifyOtp(VerifyOtpRequest request) {
        boolean valid = otpService.peekOtp(request.getEmail(), request.getOtpCode());
        if (!valid) {
            throw new AppException(ErrorCode.OTP_INVALID);
        }
        // Chỉ xác nhận OTP hợp lệ, chưa tiêu mã ở bước này.
        // Mã OTP sẽ thực sự bị tiêu (xóa khỏi store) ở bước resetPassword().
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        boolean valid = otpService.verifyOtp(request.getEmail(), request.getOtpCode());
        if (!valid) {
            throw new AppException(ErrorCode.OTP_INVALID);
        }

        nguoiDung.setMatKhauHash(passwordEncoder.encode(request.getMatKhauMoi()));
        nguoiDungRepository.save(nguoiDung);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        NguoiDung nguoiDung = (NguoiDung) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (!passwordEncoder.matches(request.getMatKhauCu(), nguoiDung.getMatKhauHash())) {
            throw new AppException(ErrorCode.WRONG_OLD_PASSWORD);
        }

        nguoiDung.setMatKhauHash(passwordEncoder.encode(request.getMatKhauMoi()));
        nguoiDungRepository.save(nguoiDung);
    }

    private TokenResponse buildTokenResponse(NguoiDung nguoiDung) {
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