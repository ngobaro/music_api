package com.baro.webnhac_api.module.playlist.service;

import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.playlist.dto.PlaylistRequest;
import com.baro.webnhac_api.module.playlist.dto.PlaylistResponse;

import java.util.List;

public interface PlaylistService {

    List<PlaylistResponse> getMyPlaylists(NguoiDung currentUser);

    PlaylistResponse getById(Long id, NguoiDung currentUserOrNull);

    PlaylistResponse create(PlaylistRequest request, NguoiDung currentUser);

    PlaylistResponse update(Long id, PlaylistRequest request, NguoiDung currentUser);

    void delete(Long id, NguoiDung currentUser);

    PlaylistResponse addSong(Long playlistId, Long baiHatId, NguoiDung currentUser);

    void removeSong(Long playlistId, Long baiHatId, NguoiDung currentUser);

    PlaylistResponse reorder(Long playlistId, List<Long> baiHatIdsTheoThuTuMoi, NguoiDung currentUser);
}