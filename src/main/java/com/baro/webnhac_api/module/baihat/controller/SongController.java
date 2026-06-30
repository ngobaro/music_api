package com.baro.webnhac_api.module.baihat.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.baihat.dto.PlaySongRequest;
import com.baro.webnhac_api.module.baihat.dto.RejectSongRequest;
import com.baro.webnhac_api.module.baihat.dto.SongRequest;
import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import com.baro.webnhac_api.module.baihat.service.SongService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @GetMapping
    public ApiResponse<PageResponse<SongResponse>> getApprovedSongs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long theLoaiId
    ) {
        return ApiResponse.success(songService.getApprovedSongs(page, limit, search, theLoaiId));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<PageResponse<SongResponse>> getPendingSongs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ApiResponse.success(songService.getPendingSongs(page, limit));
    }

    @GetMapping("/liked")
    public ApiResponse<PageResponse<SongResponse>> getLikedSongs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @AuthenticationPrincipal NguoiDung currentUser
    ) {
        return ApiResponse.success(songService.getLikedSongs(page, limit, currentUser));
    }

    @GetMapping("/{id}")
    public ApiResponse<SongResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(songService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<SongResponse> create(@Valid @RequestBody SongRequest request,
                                            @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Đăng bài hát thành công, đang chờ duyệt", songService.create(request, currentUser));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<SongResponse> update(@PathVariable Long id,
                                            @Valid @RequestBody SongRequest request,
                                            @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Cập nhật thành công", songService.update(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        songService.delete(id, currentUser);
        return ApiResponse.success("Xóa thành công", null);
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<SongResponse> approve(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Duyệt bài hát thành công", songService.approve(id, currentUser));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<SongResponse> reject(@PathVariable Long id,
                                            @Valid @RequestBody RejectSongRequest request,
                                            @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Đã từ chối bài hát", songService.reject(id, request.getLyDoTuChoi(), currentUser));
    }

    @PostMapping("/{id}/play")
    public ApiResponse<Void> play(@PathVariable Long id,
                                  @Valid @RequestBody PlaySongRequest request,
                                  @AuthenticationPrincipal NguoiDung currentUser) {
        songService.playSong(id, request.getThoiGianNgheGiay(), currentUser);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Void> like(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        songService.likeSong(id, currentUser);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{id}/like")
    public ApiResponse<Void> unlike(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        songService.unlikeSong(id, currentUser);
        return ApiResponse.success(null);
    }
}