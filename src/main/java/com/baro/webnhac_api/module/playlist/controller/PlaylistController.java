package com.baro.webnhac_api.module.playlist.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.playlist.dto.*;
import com.baro.webnhac_api.module.playlist.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping("/me")
    public ApiResponse<List<PlaylistResponse>> getMyPlaylists(@AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success(playlistService.getMyPlaylists(currentUser));
    }

    @GetMapping("/{id}")
    public ApiResponse<PlaylistResponse> getById(@PathVariable Long id,
                                                 @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success(playlistService.getById(id, currentUser));
    }

    @PostMapping
    public ApiResponse<PlaylistResponse> create(@Valid @RequestBody PlaylistRequest request,
                                                @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Tạo playlist thành công", playlistService.create(request, currentUser));
    }

    @PatchMapping("/{id}")
    public ApiResponse<PlaylistResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody PlaylistRequest request,
                                                @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Cập nhật thành công", playlistService.update(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        playlistService.delete(id, currentUser);
        return ApiResponse.success("Xóa thành công", null);
    }

    @PostMapping("/{id}/songs")
    public ApiResponse<PlaylistResponse> addSong(@PathVariable Long id,
                                                 @Valid @RequestBody AddSongToPlaylistRequest request,
                                                 @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Thêm bài hát thành công",
                playlistService.addSong(id, request.getBaiHatId(), currentUser));
    }

    @DeleteMapping("/{id}/songs/{songId}")
    public ApiResponse<Void> removeSong(@PathVariable Long id, @PathVariable Long songId,
                                        @AuthenticationPrincipal NguoiDung currentUser) {
        playlistService.removeSong(id, songId, currentUser);
        return ApiResponse.success("Gỡ bài hát thành công", null);
    }

    @PatchMapping("/{id}/songs/reorder")
    public ApiResponse<PlaylistResponse> reorder(@PathVariable Long id,
                                                 @Valid @RequestBody ReorderPlaylistRequest request,
                                                 @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Sắp xếp lại thành công",
                playlistService.reorder(id, request.getBaiHatIds(), currentUser));
    }
}