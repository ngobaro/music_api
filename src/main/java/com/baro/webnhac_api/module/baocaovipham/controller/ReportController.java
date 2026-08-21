package com.baro.webnhac_api.module.baocaovipham.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.baocaovipham.dto.ReportRequest;
import com.baro.webnhac_api.module.baocaovipham.dto.ReportResponse;
import com.baro.webnhac_api.module.baocaovipham.service.ReportService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public ApiResponse<ReportResponse> create(@Valid @RequestBody ReportRequest request,
                                              @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Báo cáo vi phạm đã được gửi", reportService.create(request, currentUser));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<PageResponse<ReportResponse>> getReports(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @RequestParam(defaultValue = "CHO_XU_LY") String trangThai
    ) {
        return ApiResponse.success(reportService.getReports(page, limit, trangThai));
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<ReportResponse> resolve(@PathVariable Long id,
                                               @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Đã xử lý báo cáo", reportService.resolve(id, currentUser));
    }

    @PatchMapping("/{id}/dismiss")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<ReportResponse> dismiss(@PathVariable Long id,
                                               @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Đã bỏ qua báo cáo", reportService.dismiss(id, currentUser));
    }
}