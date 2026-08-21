package com.baro.webnhac_api.module.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RevenueSummaryResponse {
    private long tongDoanhThu;
    private long soGiaoDichThanhCong;
}
