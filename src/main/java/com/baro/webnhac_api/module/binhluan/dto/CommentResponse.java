package com.baro.webnhac_api.module.binhluan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentResponse {
    private Long id;
    private Long nguoiDungId;
    private String hoTenNguoiDung;
    private String anhDaiDienNguoiDung;
    private String noiDung;
    private Long binhLuanChaId;
    private LocalDateTime createdAt;
}