package com.baro.webnhac_api.module.cauhinhhethong.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSystemConfigRequest {

    @NotBlank(message = "Giá trị không được để trống")
    private String giaTri;
}