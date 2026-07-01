package com.baro.webnhac_api.module.baocaovipham.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.baocaovipham.dto.ReportRequest;
import com.baro.webnhac_api.module.baocaovipham.dto.ReportResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;

public interface ReportService {

    ReportResponse create(ReportRequest request, NguoiDung currentUser);

    PageResponse<ReportResponse> getReports(int page, int limit, String trangThai);

    ReportResponse resolve(Long id, NguoiDung nguoiXuLy);

    ReportResponse dismiss(Long id, NguoiDung nguoiXuLy);
}