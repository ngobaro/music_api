package com.baro.webnhac_api.module.yeucaunhacsi.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.yeucaunhacsi.dto.ArtistRequestDto;
import com.baro.webnhac_api.module.yeucaunhacsi.dto.ArtistRequestResponse;
import com.baro.webnhac_api.module.yeucaunhacsi.dto.RejectArtistRequest;
import com.baro.webnhac_api.module.yeucaunhacsi.service.ArtistRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/artist-requests")
@RequiredArgsConstructor
public class ArtistRequestController {

    private final ArtistRequestService artistRequestService;

    @PostMapping
    public ApiResponse<ArtistRequestResponse> create(@Valid @RequestBody ArtistRequestDto request,
                                                     @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Gửi yêu cầu thành công, vui lòng chờ duyệt",
                artistRequestService.createRequest(request, currentUser));
    }

    @GetMapping("/me")
    public ApiResponse<List<ArtistRequestResponse>> getMyRequests(@AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success(artistRequestService.getMyRequests(currentUser));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<PageResponse<ArtistRequestResponse>> getPendingRequests(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit
    ) {
        return ApiResponse.success(artistRequestService.getPendingRequests(page, limit));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<ArtistRequestResponse> approve(@PathVariable Long id,
                                                      @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Duyệt thành công, user đã trở thành nhạc sĩ",
                artistRequestService.approve(id, currentUser));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<ArtistRequestResponse> reject(@PathVariable Long id,
                                                     @Valid @RequestBody RejectArtistRequest request,
                                                     @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Đã từ chối yêu cầu",
                artistRequestService.reject(id, request.getLyDoTuChoi(), currentUser));
    }
}