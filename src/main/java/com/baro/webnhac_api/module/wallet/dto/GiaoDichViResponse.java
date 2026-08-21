package com.baro.webnhac_api.module.wallet.dto;

import com.baro.webnhac_api.module.wallet.entity.GiaoDichVi;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GiaoDichViResponse {
    private Long id;
    private GiaoDichVi.LoaiGiaoDich loaiGiaoDich;
    private BigDecimal soTien;
    private Long baiHatId;
    private String moTa;
    private LocalDateTime createdAt;
}