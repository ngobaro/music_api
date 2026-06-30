package com.baro.webnhac_api.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "Vui lòng nhập email hoặc số điện thoại")
    private String tenDangNhap; // email hoặc soDienThoai

    @NotBlank(message = "Vui lòng nhập mật khẩu")
    private String matKhau;
}