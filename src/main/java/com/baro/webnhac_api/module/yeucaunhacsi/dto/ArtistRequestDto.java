package com.baro.webnhac_api.module.yeucaunhacsi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArtistRequestDto {

    @NotBlank(message = "Tên nghệ sĩ không được để trống")
    private String tenNgheSi;

    private String moTa;
}