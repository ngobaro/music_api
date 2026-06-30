package com.baro.webnhac_api.module.theloai.service;

import com.baro.webnhac_api.module.theloai.dto.TheLoaiRequest;
import com.baro.webnhac_api.module.theloai.dto.TheLoaiResponse;

import java.util.List;

public interface TheLoaiService {
    List<TheLoaiResponse> getAll();
    TheLoaiResponse create(TheLoaiRequest request);
    TheLoaiResponse update(Long id, TheLoaiRequest request);
    void delete(Long id);
}