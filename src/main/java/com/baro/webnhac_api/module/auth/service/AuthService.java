package com.baro.webnhac_api.module.auth.service;

import com.baro.webnhac_api.module.auth.dto.LoginRequest;
import com.baro.webnhac_api.module.auth.dto.RegisterRequest;
import com.baro.webnhac_api.module.auth.dto.TokenResponse;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;

public interface AuthService {

    TokenResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    TokenResponse refreshToken(String refreshToken);

    UserResponse getCurrentUser();
}