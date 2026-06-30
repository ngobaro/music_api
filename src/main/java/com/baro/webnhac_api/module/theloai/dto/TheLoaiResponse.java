package com.baro.webnhac_api.module.theloai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TheLoaiResponse {
    private Long id;
    private String tenTheLoai;
    private String anhDaiDien;
}