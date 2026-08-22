package com.baro.webnhac_api.module.theodoinhacsi.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistDashboardResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistProfileResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistSummaryResponse;

public interface FollowService {

    void follow(Long nhacSiId, NguoiDung currentUser);

    void unfollow(Long nhacSiId, NguoiDung currentUser);

    ArtistProfileResponse getArtistProfile(Long nhacSiId);

    ArtistDashboardResponse getMyDashboard(NguoiDung currentUser);

    /**
     * sort = "popular" (mặc định, theo tổng lượt nghe) hoặc "recent" (nghệ sĩ mới).
     * search khác rỗng thì bỏ qua sort, tìm theo tên.
     */
    PageResponse<ArtistSummaryResponse> getArtists(String sort, int page, int limit, String search);
}
