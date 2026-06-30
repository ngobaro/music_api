package com.baro.webnhac_api.module.album.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectAlbumRequest {

    @NotBlank(message = "Vui lòng nhập lý do từ chối")
    private String lyDoTuChoi;
}