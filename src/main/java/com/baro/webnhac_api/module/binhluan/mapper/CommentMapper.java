package com.baro.webnhac_api.module.binhluan.mapper;

import com.baro.webnhac_api.module.binhluan.dto.CommentResponse;
import com.baro.webnhac_api.module.binhluan.entity.BinhLuan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(target = "nguoiDungId", source = "nguoiDung.id")
    @Mapping(target = "hoTenNguoiDung", source = "nguoiDung.hoTen")
    @Mapping(target = "anhDaiDienNguoiDung", source = "nguoiDung.anhDaiDien")
    @Mapping(target = "binhLuanChaId", source = "binhLuanCha.id")
    CommentResponse toResponse(BinhLuan binhLuan);
}