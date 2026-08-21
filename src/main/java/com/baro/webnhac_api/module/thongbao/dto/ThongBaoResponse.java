package com.baro.webnhac_api.module.thongbao.dto;

import com.baro.webnhac_api.module.thongbao.entity.ThongBao;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ThongBaoResponse {
    private Long id;
    private ThongBao.LoaiThongBao loai;
    private String noiDung;
    private Boolean daDoc;
    private Long lienQuanId;
    private LocalDateTime createdAt;
}