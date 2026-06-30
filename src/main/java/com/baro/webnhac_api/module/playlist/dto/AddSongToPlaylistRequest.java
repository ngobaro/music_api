package com.baro.webnhac_api.module.playlist.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddSongToPlaylistRequest {

    @NotNull(message = "baiHatId không được để trống")
    private Long baiHatId;
}