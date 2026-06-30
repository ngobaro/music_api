package com.baro.webnhac_api.module.playlist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlaylistSongItem {
    private Long baiHatId;
    private String tenBaiHat;
    private String tenNhacSi;
    private String anhCoverUrl;
    private String fileAudioUrl;
    private Integer thoiLuongGiay;
    private Integer thuTu;
}