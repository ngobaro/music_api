package com.baro.webnhac_api.module.payment.mapper;

import com.baro.webnhac_api.module.payment.dto.PaymentResponse;
import com.baro.webnhac_api.module.payment.entity.GiaoDichThanhToan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "nguoiDungId", source = "nguoiDung.id")
    @Mapping(target = "tenGoi", source = "goiThanhVien.tenGoi")
    PaymentResponse toResponse(GiaoDichThanhToan giaoDich);
}