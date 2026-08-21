package com.baro.webnhac_api.module.baihat.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.baihat.dto.PlaySongRequest;
import com.baro.webnhac_api.module.baihat.dto.RejectSongRequest;
import com.baro.webnhac_api.module.baihat.dto.SongRequest;
import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import com.baro.webnhac_api.module.baihat.service.SongService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @GetMapping
    public ApiResponse<PageResponse<SongResponse>> getApprovedSongs(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long theLoaiId,
            @RequestParam(required = false) String sort
    ) {
        return ApiResponse.success(songService.getApprovedSongs(page, limit, search, theLoaiId, sort));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ApiResponse<PageResponse<SongResponse>> getPendingSongs(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit
    ) {
        return ApiResponse.success(songService.getPendingSongs(page, limit));
    }

    @GetMapping("/liked")
    public ApiResponse<PageResponse<SongResponse>> getLikedSongs(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @AuthenticationPrincipal NguoiDung currentUser
    ) {
        return ApiResponse.success(songService.getLikedSongs(page, limit, currentUser));
    }

    @GetMapping("/{id}")
    public ApiResponse<SongResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(songService.getById(id));
    }

    /**
     * Đăng bài hát mới.
     * Postman: Body -> form-data
     *   - key "data"      : Text, Content-Type = application/json, value = JSON thông tin bài hát
     *   - key "audioFile" : File, chọn file .mp3            (BẮT BUỘC)
     *   - key "coverFile" : File, chọn ảnh bìa               (không bắt buộc)
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<SongResponse> create(
            @RequestPart("data") @Valid SongRequest request,
            @RequestPart("audioFile") MultipartFile audioFile,
            @RequestPart(value = "coverFile", required = false) MultipartFile coverFile,
            @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Đăng bài hát thành công, đang chờ duyệt",
                songService.create(request, audioFile, coverFile, currentUser));
    }

    /**
     * Cập nhật bài hát.
     * Nếu gửi kèm "audioFile"/"coverFile" mới -> Backend tự xóa file cũ trên Appwrite và thay bằng file mới.
     * Nếu không gửi -> giữ nguyên file cũ.
     */
    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<SongResponse> update(
            @PathVariable Long id,
            @RequestPart("data") @Valid SongRequest request,
            @RequestPart(value = "audioFile", required = false) MultipartFile audioFile,
            @RequestPart(value = "coverFile", required = false) MultipartFile coverFile,
            @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Cập nhật thành công",
                songService.update(id, request, audioFile, coverFile, currentUser));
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

    @GetMapping("/history")
    public ApiResponse<PageResponse<SongResponse>> getHistory(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @AuthenticationPrincipal NguoiDung currentUser
    ) {
        return ApiResponse.success(songService.getHistory(page, limit, currentUser));
    }

    @PostMapping("/{id}/play")
    public ApiResponse<Void> play(
            @PathVariable Long id,
            @RequestBody PlaySongRequest request,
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