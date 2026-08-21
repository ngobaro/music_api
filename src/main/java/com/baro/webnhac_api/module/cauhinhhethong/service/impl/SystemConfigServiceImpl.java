package com.baro.webnhac_api.module.cauhinhhethong.service.impl;

import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.cauhinhhethong.dto.SystemConfigResponse;
import com.baro.webnhac_api.module.cauhinhhethong.entity.CauHinhHeThong;
import com.baro.webnhac_api.module.cauhinhhethong.mapper.SystemConfigMapper;
import com.baro.webnhac_api.module.cauhinhhethong.repository.CauHinhHeThongRepository;
import com.baro.webnhac_api.module.cauhinhhethong.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final CauHinhHeThongRepository repository;
    private final SystemConfigMapper mapper;

    @Override
    public List<SystemConfigResponse> getAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    public SystemConfigResponse update(String maCauHinh, String giaTri) {
        CauHinhHeThong config = repository.findByMaCauHinh(maCauHinh)
                .orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR,
                        "Không tìm thấy cấu hình: " + maCauHinh));
        config.setGiaTri(giaTri);
        return mapper.toResponse(repository.save(config));
    }

    @Override
    public String getValue(String maCauHinh, String defaultValue) {
        return repository.findByMaCauHinh(maCauHinh)
                .map(CauHinhHeThong::getGiaTri)
                .orElse(defaultValue);
    }
}