package com.baro.webnhac_api.module.baocaovipham.dto;

import com.baro.webnhac_api.module.baocaovipham.entity.BaoCaoViPham;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportRequest {

    @NotNull(message = "loaiDoiTuong không được để trống")
    private BaoCaoViPham.LoaiDoiTuong loaiDoiTuong;

    @NotNull(message = "doiTuongId không được để trống")
    private Long doiTuongId;

    @NotBlank(message = "Vui lòng nhập lý do báo cáo")
    private String lyDo;
}