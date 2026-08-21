package com.baro.webnhac_api.module.membership.dto;

import com.baro.webnhac_api.enums.GoiThanhVien;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MembershipPlanResponse {
    private Long id;
    private GoiThanhVien tenGoi;
    private Long gia;
    private Integer thoiHanNgay;
    private String bitrateToidDa;
    private Boolean coQuangCao;
    private Integer gioiHanDownload;
    private String moTa;
}