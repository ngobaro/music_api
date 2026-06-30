package com.baro.webnhac_api.module.theloai.mapper;

import com.baro.webnhac_api.module.theloai.dto.TheLoaiResponse;
import com.baro.webnhac_api.module.theloai.entity.TheLoai;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TheLoaiMapper {
    TheLoaiResponse toResponse(TheLoai theLoai);
}