package com.baro.webnhac_api.module.playlist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlaylistResponse {
    private Long id;
    private Long nguoiDungId;
    private String tenPlaylist;
    private String anhCoverUrl;
    private Boolean congKhai;
    private Integer soLuongBaiHat;
    private LocalDateTime createdAt;

    // chỉ có giá trị khi gọi API chi tiết (GET /playlists/:id)
    private List<PlaylistSongItem> baiHats;
}