package com.baro.webnhac_api.module.baihat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SongRequest {

    @NotBlank(message = "Tên bài hát không được để trống")
    private String tenBaiHat;

    private Long albumId;       // có thể null nếu bài hát đứng lẻ, không thuộc album nào
    private Long theLoaiId;

    @NotBlank(message = "fileAudioId không được để trống (file đã upload lên Appwrite)")
    private String fileAudioId;

    @NotBlank(message = "fileAudioUrl không được để trống")
    private String fileAudioUrl;

    private String anhCoverId;
    private String anhCoverUrl;
    private String loiBaiHat;

    @NotNull(message = "Cần truyền thời lượng bài hát (giây)")
    private Integer thoiLuongGiay;

    private LocalDate ngayPhatHanh;
}