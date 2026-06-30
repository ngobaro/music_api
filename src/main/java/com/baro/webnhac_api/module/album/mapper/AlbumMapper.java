package com.baro.webnhac_api.module.album.mapper;

import com.baro.webnhac_api.module.album.dto.AlbumResponse;
import com.baro.webnhac_api.module.album.entity.Album;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AlbumMapper {

    @Mapping(target = "nhacSiId", source = "nhacSi.id")
    @Mapping(target = "tenNhacSi", source = "nhacSi.hoTen")
    @Mapping(target = "anhDaiDienNhacSi", source = "nhacSi.anhDaiDien")
    AlbumResponse toResponse(Album album);
}