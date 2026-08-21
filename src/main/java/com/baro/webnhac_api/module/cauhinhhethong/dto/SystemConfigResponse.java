package com.baro.webnhac_api.module.cauhinhhethong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SystemConfigResponse {
    private Long id;
    private String maCauHinh;
    private String giaTri;
    private String moTa;
}