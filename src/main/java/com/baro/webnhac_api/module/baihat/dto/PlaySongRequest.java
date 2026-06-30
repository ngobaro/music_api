package com.baro.webnhac_api.module.baihat.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlaySongRequest {

    @NotNull(message = "Cần truyền số giây đã nghe")
    private Integer thoiGianNgheGiay;
}