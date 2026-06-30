package com.baro.webnhac_api.module.yeucaunhacsi.dto;

import com.baro.webnhac_api.enums.TrangThaiDuyet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtistRequestResponse {
    private Long id;
    private Long nguoiDungId;
    private String hoTenNguoiDung;
    private String tenNgheSi;
    private String moTa;
    private TrangThaiDuyet trangThai;
    private String lyDoTuChoi;
    private LocalDateTime createdAt;
}