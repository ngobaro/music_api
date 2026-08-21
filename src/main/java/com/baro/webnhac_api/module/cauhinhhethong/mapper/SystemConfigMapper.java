package com.baro.webnhac_api.module.cauhinhhethong.mapper;

import com.baro.webnhac_api.module.cauhinhhethong.dto.SystemConfigResponse;
import com.baro.webnhac_api.module.cauhinhhethong.entity.CauHinhHeThong;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SystemConfigMapper {
    SystemConfigResponse toResponse(CauHinhHeThong entity);
}