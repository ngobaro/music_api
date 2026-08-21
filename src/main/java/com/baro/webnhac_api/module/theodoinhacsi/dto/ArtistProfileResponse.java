package com.baro.webnhac_api.module.theodoinhacsi.dto;

import com.baro.webnhac_api.module.album.dto.AlbumResponse;
import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtistProfileResponse {
    private Long id;
    private String hoTen;
    private String anhDaiDien;
    private long soNguoiTheoDoi;
    private long tongLuotNghe;
    private List<SongResponse> baiHatNoiBat;   // top 5 bài nghe nhiều nhất
    private List<SongResponse> baiHatGanDay;   // top 5 bài đăng gần đây nhất
    private List<AlbumResponse> albums;
}