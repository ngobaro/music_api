package com.baro.webnhac_api.module.baihat.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.baihat.dto.SongRequest;
import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import org.springframework.web.multipart.MultipartFile;

public interface SongService {

    PageResponse<SongResponse> getApprovedSongs(int page, int limit, String search, Long theLoaiId, String sort);

    SongResponse getById(Long id);

    SongResponse create(SongRequest request, MultipartFile audioFile, MultipartFile coverFile, NguoiDung nhacSi);

    SongResponse update(Long id, SongRequest request, MultipartFile audioFile, MultipartFile coverFile, NguoiDung currentUser);

    void delete(Long id, NguoiDung currentUser);

    PageResponse<SongResponse> getPendingSongs(int page, int limit);

    SongResponse approve(Long id, NguoiDung nguoiDuyet);

    SongResponse reject(Long id, String lyDoTuChoi, NguoiDung nguoiDuyet);

    void playSong(Long id, Integer thoiGianNgheGiay, NguoiDung currentUser);

    void likeSong(Long id, NguoiDung currentUser);

    void unlikeSong(Long id, NguoiDung currentUser);

    PageResponse<SongResponse> getLikedSongs(int page, int limit, NguoiDung currentUser);

    PageResponse<SongResponse> getHistory(int page, int limit, NguoiDung currentUser);
}