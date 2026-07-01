package com.baro.webnhac_api.module.binhluan.service;

import com.baro.webnhac_api.module.binhluan.dto.CommentRequest;
import com.baro.webnhac_api.module.binhluan.dto.CommentResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;

import java.util.List;

public interface CommentService {

    List<CommentResponse> getComments(Long baiHatId, Long albumId);

    CommentResponse create(CommentRequest request, NguoiDung currentUser);

    void delete(Long id, NguoiDung currentUser);
}