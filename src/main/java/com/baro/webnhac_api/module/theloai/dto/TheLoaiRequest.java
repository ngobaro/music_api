package com.baro.webnhac_api.module.theloai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TheLoaiRequest {

    @NotBlank(message = "Tên thể loại không được để trống")
    private String tenTheLoai;

    private String anhDaiDien;
}