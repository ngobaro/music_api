package com.baro.webnhac_api.module.baocaovipham.mapper;

import com.baro.webnhac_api.module.baocaovipham.dto.ReportResponse;
import com.baro.webnhac_api.module.baocaovipham.entity.BaoCaoViPham;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReportMapper {

    @Mapping(target = "nguoiBaoCaoId", source = "nguoiBaoCao.id")
    @Mapping(target = "hoTenNguoiBaoCao", source = "nguoiBaoCao.hoTen")
    ReportResponse toResponse(BaoCaoViPham baoCao);
}