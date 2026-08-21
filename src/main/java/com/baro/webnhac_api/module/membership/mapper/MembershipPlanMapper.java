package com.baro.webnhac_api.module.membership.mapper;

import com.baro.webnhac_api.module.membership.dto.MembershipPlanResponse;
import com.baro.webnhac_api.module.membership.entity.GoiThanhVienEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MembershipPlanMapper {
    MembershipPlanResponse toResponse(GoiThanhVienEntity entity);
}