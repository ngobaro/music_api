package com.baro.webnhac_api.module.album.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AlbumRequest {

    @NotBlank(message = "Tên album không được để trống")
    private String tenAlbum;

    private String anhCoverId;
    private String anhCoverUrl;
    private String moTa;
    private LocalDate ngayPhatHanh;
}