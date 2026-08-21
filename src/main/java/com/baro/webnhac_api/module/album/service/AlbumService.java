package com.baro.webnhac_api.module.album.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.album.dto.AlbumRequest;
import com.baro.webnhac_api.module.album.dto.AlbumResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;

public interface AlbumService {

    PageResponse<AlbumResponse> getApprovedAlbums(int page, int limit, String search);

    AlbumResponse getById(Long id);

    AlbumResponse create(AlbumRequest request, NguoiDung nhacSi);

    AlbumResponse update(Long id, AlbumRequest request, NguoiDung currentUser);

    void delete(Long id, NguoiDung currentUser);

    PageResponse<AlbumResponse> getPendingAlbums(int page, int limit);

    AlbumResponse approve(Long id, NguoiDung nguoiDuyet);

    AlbumResponse reject(Long id, String lyDoTuChoi, NguoiDung nguoiDuyet);

    void likeAlbum(Long id, NguoiDung currentUser);

    void unlikeAlbum(Long id, NguoiDung currentUser);
}