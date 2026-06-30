package com.baro.webnhac_api.module.playlist.mapper;

import com.baro.webnhac_api.module.playlist.dto.PlaylistResponse;
import com.baro.webnhac_api.module.playlist.dto.PlaylistSongItem;
import com.baro.webnhac_api.module.playlist.entity.Playlist;
import com.baro.webnhac_api.module.playlist.entity.PlaylistBaiHat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PlaylistMapper {

    @Mapping(target = "nguoiDungId", source = "nguoiDung.id")
    @Mapping(target = "soLuongBaiHat", ignore = true) // set tay ở Service vì cần query riêng
    @Mapping(target = "baiHats", ignore = true)        // set tay ở Service khi cần chi tiết
    PlaylistResponse toResponse(Playlist playlist);

    @Mapping(target = "baiHatId", source = "baiHat.id")
    @Mapping(target = "tenBaiHat", source = "baiHat.tenBaiHat")
    @Mapping(target = "tenNhacSi", source = "baiHat.nhacSi.hoTen")
    @Mapping(target = "anhCoverUrl", source = "baiHat.anhCoverUrl")
    @Mapping(target = "fileAudioUrl", source = "baiHat.fileAudioUrl")
    @Mapping(target = "thoiLuongGiay", source = "baiHat.thoiLuongGiay")
    PlaylistSongItem toSongItem(PlaylistBaiHat playlistBaiHat);
}