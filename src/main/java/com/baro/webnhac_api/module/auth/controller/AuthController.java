// src/main/java/com/baro/webnhac_api/module/auth/controller/AuthController.java
package com.baro.webnhac_api.module.auth.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.module.auth.dto.ChangePasswordRequest;
import com.baro.webnhac_api.module.auth.dto.ForgotPasswordRequest;
import com.baro.webnhac_api.module.auth.dto.GoogleLoginRequest;
import com.baro.webnhac_api.module.auth.dto.LoginRequest;
import com.baro.webnhac_api.module.auth.dto.RefreshTokenRequest;
import com.baro.webnhac_api.module.auth.dto.RegisterRequest;
import com.baro.webnhac_api.module.auth.dto.ResetPasswordRequest;
import com.baro.webnhac_api.module.auth.dto.TokenResponse;
import com.baro.webnhac_api.module.auth.dto.VerifyOtpRequest;
import com.baro.webnhac_api.module.auth.service.AuthService;
import com.baro.webnhac_api.module.auth.service.GoogleOAuthService;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final GoogleOAuthService googleOAuthService;

    @PostMapping("/register")
    public ApiResponse<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success("Đăng ký thành công", authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("Đăng nhập thành công", authService.login(request));
    }

    @PostMapping("/google")
    public ApiResponse<TokenResponse> loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        return ApiResponse.success("Đăng nhập Google thành công",
                googleOAuthService.loginWithGoogleToken(request.getIdToken()));
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        // JWT stateless: FE chỉ cần xóa token ở client.
        // Nếu sau này muốn revoke token thật sự, cần thêm bảng blacklist token.
        return ApiResponse.success("Đăng xuất thành công", null);
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> getCurrentUser() {
        return ApiResponse.success(authService.getCurrentUser());
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ApiResponse.success("Đã gửi mã OTP về email", null);
    }

    @PostMapping("/verify-otp")
    public ApiResponse<Void> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyOtp(request);
        return ApiResponse.success("Mã OTP hợp lệ", null);
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ApiResponse.success("Đặt lại mật khẩu thành công", null);
    }

    @PatchMapping("/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ApiResponse.success("Đổi mật khẩu thành công", null);
    }
}