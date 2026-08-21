package com.baro.webnhac_api.module.baihat.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlaySongRequest {

    @NotNull(message = "Thời gian nghe không được để trống")
    @Min(value = 0, message = "Thời gian nghe phải lớn hơn hoặc bằng 0 giây")
    private Integer thoiGianNgheGiay;

}