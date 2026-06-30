package com.baro.webnhac_api.module.yeucaunhacsi.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.yeucaunhacsi.dto.ArtistRequestDto;
import com.baro.webnhac_api.module.yeucaunhacsi.dto.ArtistRequestResponse;

import java.util.List;

public interface ArtistRequestService {

    ArtistRequestResponse createRequest(ArtistRequestDto request, NguoiDung currentUser);

    List<ArtistRequestResponse> getMyRequests(NguoiDung currentUser);

    PageResponse<ArtistRequestResponse> getPendingRequests(int page, int limit);

    ArtistRequestResponse approve(Long id, NguoiDung nguoiDuyet);

    ArtistRequestResponse reject(Long id, String lyDoTuChoi, NguoiDung nguoiDuyet);
}