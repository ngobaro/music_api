package com.baro.webnhac_api.module.yeucaunhacsi.mapper;

import com.baro.webnhac_api.module.yeucaunhacsi.dto.ArtistRequestResponse;
import com.baro.webnhac_api.module.yeucaunhacsi.entity.YeuCauTroThanhNhacSi;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ArtistRequestMapper {

    @Mapping(target = "nguoiDungId", source = "nguoiDung.id")
    @Mapping(target = "hoTenNguoiDung", source = "nguoiDung.hoTen")
    ArtistRequestResponse toResponse(YeuCauTroThanhNhacSi entity);
}