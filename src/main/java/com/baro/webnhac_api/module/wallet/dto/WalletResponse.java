package com.baro.webnhac_api.module.wallet.dto;

import com.baro.webnhac_api.common.dto.PageResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WalletResponse {
    private Long viId;
    private BigDecimal soDu;
    private PageResponse<GiaoDichViResponse> giaoDichs;
}