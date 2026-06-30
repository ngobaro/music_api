package com.baro.webnhac_api.module.playlist.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlaylistRequest {

    @NotBlank(message = "Tên playlist không được để trống")
    private String tenPlaylist;

    private String anhCoverUrl;
    private Boolean congKhai;
}