package com.baro.webnhac_api.module.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePaymentRequest {

    @NotNull(message = "goiThanhVienId không được để trống")
    private Long goiThanhVienId;

    private String ipAddress; // lấy từ request hoặc truyền từ FE
}