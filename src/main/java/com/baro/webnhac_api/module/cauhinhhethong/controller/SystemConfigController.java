package com.baro.webnhac_api.module.cauhinhhethong.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.module.cauhinhhethong.dto.SystemConfigResponse;
import com.baro.webnhac_api.module.cauhinhhethong.dto.UpdateSystemConfigRequest;
import com.baro.webnhac_api.module.cauhinhhethong.service.SystemConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system-configs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    @GetMapping
    public ApiResponse<List<SystemConfigResponse>> getAll() {
        return ApiResponse.success(systemConfigService.getAll());
    }

    @PatchMapping("/{maCauHinh}")
    public ApiResponse<SystemConfigResponse> update(@PathVariable String maCauHinh,
                                                    @Valid @RequestBody UpdateSystemConfigRequest request) {
        return ApiResponse.success("Cập nhật cấu hình thành công",
                systemConfigService.update(maCauHinh, request.getGiaTri()));
    }
}