package com.baro.webnhac_api.module.theodoinhacsi.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistDashboardResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistProfileResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistSummaryResponse;
import com.baro.webnhac_api.module.theodoinhacsi.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ArtistController {

    private final FollowService followService;

    // ===== Danh sách nghệ sĩ nổi bật / gần đây (cho sidebar) =====
    @GetMapping("/artists")
    public ApiResponse<PageResponse<ArtistSummaryResponse>> getArtists(
            @RequestParam(defaultValue = "popular") String sort,   // "popular" | "recent"
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @RequestParam(required = false) String search
    ) {
        return ApiResponse.success(followService.getArtists(sort, page, limit, search));
    }

    // ===== Trang nhạc sĩ (public) =====
    @GetMapping("/artists/{id}")
    public ApiResponse<ArtistProfileResponse> getProfile(@PathVariable Long id) {
        return ApiResponse.success(followService.getArtistProfile(id));
    }

    // ===== Dashboard nhạc sĩ (chỉ nhạc sĩ xem của mình) =====
    @GetMapping("/artists/me/dashboard")
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<ArtistDashboardResponse> getDashboard(@AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success(followService.getMyDashboard(currentUser));
    }

    // ===== Theo dõi / bỏ theo dõi =====
    @PostMapping("/artists/{id}/follow")
    public ApiResponse<Void> follow(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        followService.follow(id, currentUser);
        return ApiResponse.success("Đã theo dõi nhạc sĩ", null);
    }

    @DeleteMapping("/artists/{id}/follow")
    public ApiResponse<Void> unfollow(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        followService.unfollow(id, currentUser);
        return ApiResponse.success("Đã bỏ theo dõi", null);
    }
}
