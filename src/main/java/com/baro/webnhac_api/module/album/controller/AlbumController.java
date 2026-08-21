package com.baro.webnhac_api.module.album.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.album.dto.AlbumRequest;
import com.baro.webnhac_api.module.album.dto.AlbumResponse;
import com.baro.webnhac_api.module.album.dto.RejectAlbumRequest;
import com.baro.webnhac_api.module.album.service.AlbumService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping
    public ApiResponse<PageResponse<AlbumResponse>> getApprovedAlbums(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @RequestParam(required = false) String search
    ) {
        return ApiResponse.success(albumService.getApprovedAlbums(page, limit, search));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<PageResponse<AlbumResponse>> getPendingAlbums(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit
    ) {
        return ApiResponse.success(albumService.getPendingAlbums(page, limit));
    }

    @GetMapping("/{id}")
    public ApiResponse<AlbumResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(albumService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<AlbumResponse> create(@Valid @RequestBody AlbumRequest request,
                                             @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Tạo album thành công, đang chờ duyệt", albumService.create(request, currentUser));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<AlbumResponse> update(@PathVariable Long id,
                                             @Valid @RequestBody AlbumRequest request,
                                             @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Cập nhật thành công", albumService.update(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        albumService.delete(id, currentUser);
        return ApiResponse.success("Xóa thành công", null);
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<AlbumResponse> approve(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Duyệt album thành công", albumService.approve(id, currentUser));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<AlbumResponse> reject(@PathVariable Long id,
                                             @Valid @RequestBody RejectAlbumRequest request,
                                             @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Đã từ chối album", albumService.reject(id, request.getLyDoTuChoi(), currentUser));
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Void> like(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        albumService.likeAlbum(id, currentUser);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{id}/like")
    public ApiResponse<Void> unlike(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        albumService.unlikeAlbum(id, currentUser);
        return ApiResponse.success(null);
    }
}