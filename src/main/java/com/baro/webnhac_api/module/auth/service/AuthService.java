// src/main/java/com/baro/webnhac_api/module/auth/service/AuthService.java
package com.baro.webnhac_api.module.auth.service;

import com.baro.webnhac_api.module.auth.dto.ChangePasswordRequest;
import com.baro.webnhac_api.module.auth.dto.ForgotPasswordRequest;
import com.baro.webnhac_api.module.auth.dto.LoginRequest;
import com.baro.webnhac_api.module.auth.dto.RegisterRequest;
import com.baro.webnhac_api.module.auth.dto.ResetPasswordRequest;
import com.baro.webnhac_api.module.auth.dto.TokenResponse;
import com.baro.webnhac_api.module.auth.dto.VerifyOtpRequest;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;

public interface AuthService {

    TokenResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    TokenResponse refreshToken(String refreshToken);

    UserResponse getCurrentUser();

    void forgotPassword(ForgotPasswordRequest request);

    void verifyOtp(VerifyOtpRequest request);

    void resetPassword(ResetPasswordRequest request);

    void changePassword(ChangePasswordRequest request);
}