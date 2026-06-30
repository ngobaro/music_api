package com.baro.webnhac_api.module.nguoidung.mapper;

import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import org.mapstruct.Mapper;

/**
 * MapStruct tự sinh code implement (UserMapperImpl) lúc compile,
 * nằm ở target/generated-sources/annotations -> không cần viết tay.
 * componentModel = "spring" để Spring tự inject @Autowired được như 1 Bean bình thường.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toUserResponse(NguoiDung nguoiDung);
}