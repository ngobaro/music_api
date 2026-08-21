package com.baro.webnhac_api.module.payment.dto;

import com.baro.webnhac_api.module.payment.entity.GiaoDichThanhToan;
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
public class PaymentResponse {
    private Long id;
    private Long nguoiDungId;
    private String tenGoi;
    private String maGiaoDich;
    private BigDecimal soTien;
    private GiaoDichThanhToan.TrangThaiThanhToan trangThai;
    private LocalDateTime ngayThanhToan;
    private LocalDateTime ngayKetThucGoi;
    private LocalDateTime createdAt;
}