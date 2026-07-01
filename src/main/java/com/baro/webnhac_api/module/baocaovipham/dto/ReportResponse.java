package com.baro.webnhac_api.module.baocaovipham.dto;

import com.baro.webnhac_api.module.baocaovipham.entity.BaoCaoViPham;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReportResponse {
    private Long id;
    private Long nguoiBaoCaoId;
    private String hoTenNguoiBaoCao;
    private BaoCaoViPham.LoaiDoiTuong loaiDoiTuong;
    private Long doiTuongId;
    private String lyDo;
    private BaoCaoViPham.TrangThaiBaoCao trangThai;
    private LocalDateTime createdAt;
}