package com.baro.webnhac_api.module.theodoinhacsi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtistSummaryResponse {
    private Long id;
    private String hoTen;
    private String anhDaiDien;
    private long soNguoiTheoDoi;
    private long tongLuotNghe;
}