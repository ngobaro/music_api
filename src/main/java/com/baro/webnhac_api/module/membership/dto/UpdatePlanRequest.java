package com.baro.webnhac_api.module.membership.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdatePlanRequest {
    private Long gia;
    private String bitrateToidDa;
    private Boolean coQuangCao;
    private Integer gioiHanDownload;
    private String moTa;
    private Boolean laHoatDong;
}