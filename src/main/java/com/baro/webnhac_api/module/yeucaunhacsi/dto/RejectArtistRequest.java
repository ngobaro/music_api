package com.baro.webnhac_api.module.yeucaunhacsi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectArtistRequest {

    @NotBlank(message = "Vui lòng nhập lý do từ chối")
    private String lyDoTuChoi;
}