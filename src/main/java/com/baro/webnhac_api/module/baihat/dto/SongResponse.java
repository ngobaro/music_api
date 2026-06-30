package com.baro.webnhac_api.module.baihat.dto;

import com.baro.webnhac_api.enums.TrangThaiDuyet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SongResponse {
    private Long id;
    private String tenBaiHat;

    // thông tin nhạc sĩ kèm theo
    private Long nhacSiId;
    private String tenNhacSi;
    private String anhDaiDienNhacSi;

    // thông tin album kèm theo (có thể null)
    private Long albumId;
    private String tenAlbum;

    private String tenTheLoai;

    private String fileAudioUrl;
    private String anhCoverUrl;
    private String loiBaiHat;
    private Integer thoiLuongGiay;
    private Long luotNghe;
    private Long luotThich;
    private TrangThaiDuyet trangThai;
    private String lyDoTuChoi;
    private LocalDate ngayPhatHanh;
    private LocalDateTime createdAt;
}