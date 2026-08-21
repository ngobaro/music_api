package com.baro.webnhac_api.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GoogleLoginRequest {

    @NotBlank(message = "idToken không được để trống")
    private String idToken; // Google ID Token lấy từ Google Sign-In JS SDK
}