package com.baro.webnhac_api.module.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AdjustWalletRequest {

    @NotNull(message = "soTien không được để trống")
    @DecimalMin(value = "0.01", message = "soTien phải lớn hơn 0")
    private BigDecimal soTien;

    // true = cộng tiền, false = trừ tiền
    @NotNull
    private Boolean laCong;

    @NotBlank(message = "Vui lòng nhập lý do điều chỉnh")
    private String moTa;
}