package com.baro.webnhac_api.module.cauhinhhethong.service;

import com.baro.webnhac_api.module.cauhinhhethong.dto.SystemConfigResponse;

import java.util.List;

public interface SystemConfigService {

    List<SystemConfigResponse> getAll();

    SystemConfigResponse update(String maCauHinh, String giaTri);

    String getValue(String maCauHinh, String defaultValue);
}