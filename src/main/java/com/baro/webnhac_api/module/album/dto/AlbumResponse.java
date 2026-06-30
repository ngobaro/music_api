package com.baro.webnhac_api.module.album.dto;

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
public class AlbumResponse {
    private Long id;
    private String tenAlbum;

    // thông tin nhạc sĩ kèm theo, FE không cần gọi thêm API
    private Long nhacSiId;
    private String tenNhacSi;
    private String anhDaiDienNhacSi;

    private String anhCoverUrl;
    private String moTa;
    private TrangThaiDuyet trangThai;
    private String lyDoTuChoi;
    private LocalDate ngayPhatHanh;
    private LocalDateTime createdAt;
}