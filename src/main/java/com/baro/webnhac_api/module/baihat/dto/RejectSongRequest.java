package com.baro.webnhac_api.module.baihat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectSongRequest {

    @NotBlank(message = "Vui lòng nhập lý do từ chối")
    private String lyDoTuChoi;
}