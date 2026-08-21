package com.baro.webnhac_api.module.binhluan.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.binhluan.dto.CommentRequest;
import com.baro.webnhac_api.module.binhluan.dto.CommentResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;

public interface CommentService {

    PageResponse<CommentResponse> getComments(Long baiHatId, Long albumId, int page, int limit);

    CommentResponse create(CommentRequest request, NguoiDung currentUser);

    void delete(Long id, NguoiDung currentUser);
}