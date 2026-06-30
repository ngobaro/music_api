package com.baro.webnhac_api.module.nguoidung.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateStatusRequest {

    @NotNull(message = "laHoatDong không được để trống")
    private Boolean laHoatDong;
}