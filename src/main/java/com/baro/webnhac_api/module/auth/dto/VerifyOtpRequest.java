// src/main/java/com/baro/webnhac_api/module/auth/dto/VerifyOtpRequest.java
package com.baro.webnhac_api.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOtpRequest {

    @NotBlank(message = "Email không được để trống")
    private String email;

    @NotBlank(message = "Mã OTP không được để trống")
    private String otpCode;
}