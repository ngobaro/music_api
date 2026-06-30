package com.baro.webnhac_api.module.baihat.mapper;

import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import com.baro.webnhac_api.module.baihat.entity.BaiHat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SongMapper {

    @Mapping(target = "nhacSiId", source = "nhacSi.id")
    @Mapping(target = "tenNhacSi", source = "nhacSi.hoTen")
    @Mapping(target = "anhDaiDienNhacSi", source = "nhacSi.anhDaiDien")
    @Mapping(target = "albumId", source = "album.id")
    @Mapping(target = "tenAlbum", source = "album.tenAlbum")
    @Mapping(target = "tenTheLoai", source = "theLoai.tenTheLoai")
    SongResponse toResponse(BaiHat baiHat);
}