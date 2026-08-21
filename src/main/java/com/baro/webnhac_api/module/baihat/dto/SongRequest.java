package com.baro.webnhac_api.module.baihat.dto;

import jakarta.validation.constraints.NotBlank;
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

    private String loiBaiHat;

    private Integer thoiLuongGiay;

    private LocalDate ngayPhatHanh;

    // Các field dưới đây do Backend tự set sau khi upload file lên Appwrite,
    // client KHÔNG cần truyền
    private String fileAudioId;
    private String fileAudioUrl;
    private String anhCoverId;
    private String anhCoverUrl;
}