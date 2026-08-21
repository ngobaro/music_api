package com.baro.webnhac_api.module.thongbao.mapper;

import com.baro.webnhac_api.module.thongbao.dto.ThongBaoResponse;
import com.baro.webnhac_api.module.thongbao.entity.ThongBao;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ThongBaoMapper {
    ThongBaoResponse toResponse(ThongBao thongBao);
}