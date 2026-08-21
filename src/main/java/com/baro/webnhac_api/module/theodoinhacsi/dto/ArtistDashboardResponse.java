package com.baro.webnhac_api.module.theodoinhacsi.dto;

import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtistDashboardResponse {
    private long soNguoiTheoDoi;
    private long tongLuotNghe;
    private long tongBaiHat;
    private long baiHatChoDuyet;
    private BigDecimal soDuVi;
    private List<SongResponse> baiHatMoiNhat;
}