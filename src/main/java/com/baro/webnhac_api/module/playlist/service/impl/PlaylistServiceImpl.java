package com.baro.webnhac_api.module.playlist.service.impl;

import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.baihat.entity.BaiHat;
import com.baro.webnhac_api.module.baihat.repository.BaiHatRepository;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.playlist.dto.PlaylistRequest;
import com.baro.webnhac_api.module.playlist.dto.PlaylistResponse;
import com.baro.webnhac_api.module.playlist.entity.Playlist;
import com.baro.webnhac_api.module.playlist.entity.PlaylistBaiHat;
import com.baro.webnhac_api.module.playlist.mapper.PlaylistMapper;
import com.baro.webnhac_api.module.playlist.repository.PlaylistBaiHatRepository;
import com.baro.webnhac_api.module.playlist.repository.PlaylistRepository;
import com.baro.webnhac_api.module.playlist.service.PlaylistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaylistServiceImpl implements PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistBaiHatRepository playlistBaiHatRepository;
    private final BaiHatRepository baiHatRepository;
    private final PlaylistMapper playlistMapper;

    @Override
    public List<PlaylistResponse> getMyPlaylists(NguoiDung currentUser) {
        return playlistRepository.findByNguoiDungIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                .map(this::toResponseWithCount)
                .toList();
    }

    @Override
    public PlaylistResponse getById(Long id, NguoiDung currentUserOrNull) {
        Playlist playlist = findOrThrow(id);

        boolean isOwner = currentUserOrNull != null && playlist.getNguoiDung().getId().equals(currentUserOrNull.getId());
        if (!playlist.getCongKhai() && !isOwner) {
            throw new AppException(ErrorCode.NOT_OWNER_OF_RESOURCE, "Playlist này ở chế độ riêng tư");
        }

        PlaylistResponse response = playlistMapper.toResponse(playlist);

        List<PlaylistBaiHat> items = playlistBaiHatRepository.findByPlaylistIdOrderByThuTuAsc(id);
        response = PlaylistResponse.builder()
                .id(response.getId())
                .nguoiDungId(response.getNguoiDungId())
                .tenPlaylist(response.getTenPlaylist())
                .anhCoverUrl(response.getAnhCoverUrl())
                .congKhai(response.getCongKhai())
                .soLuongBaiHat(items.size())
                .createdAt(response.getCreatedAt())
                .baiHats(items.stream().map(playlistMapper::toSongItem).toList())
                .build();

        return response;
    }

    @Override
    public PlaylistResponse create(PlaylistRequest request, NguoiDung currentUser) {
        Playlist playlist = Playlist.builder()
                .nguoiDung(currentUser)
                .tenPlaylist(request.getTenPlaylist())
                .anhCoverUrl(request.getAnhCoverUrl())
                .congKhai(request.getCongKhai() != null ? request.getCongKhai() : false)
                .build();

        return toResponseWithCount(playlistRepository.save(playlist));
    }

    @Override
    public PlaylistResponse update(Long id, PlaylistRequest request, NguoiDung currentUser) {
        Playlist playlist = findOrThrow(id);
        checkOwnership(playlist, currentUser);

        playlist.setTenPlaylist(request.getTenPlaylist());
        playlist.setAnhCoverUrl(request.getAnhCoverUrl());
        if (request.getCongKhai() != null) {
            playlist.setCongKhai(request.getCongKhai());
        }

        return toResponseWithCount(playlistRepository.save(playlist));
    }

    @Override
    public void delete(Long id, NguoiDung currentUser) {
        Playlist playlist = findOrThrow(id);
        checkOwnership(playlist, currentUser);
        playlistRepository.delete(playlist);
    }

    @Override
    @Transactional
    public PlaylistResponse addSong(Long playlistId, Long baiHatId, NguoiDung currentUser) {
        Playlist playlist = findOrThrow(playlistId);
        checkOwnership(playlist, currentUser);

        if (playlistBaiHatRepository.existsByPlaylistIdAndBaiHatId(playlistId, baiHatId)) {
            throw new AppException(ErrorCode.SONG_ALREADY_IN_PLAYLIST);
        }

        BaiHat baiHat = baiHatRepository.findById(baiHatId)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));

        int thuTuMoi = (int) playlistBaiHatRepository.countByPlaylistId(playlistId);

        playlistBaiHatRepository.save(PlaylistBaiHat.builder()
                .playlist(playlist)
                .baiHat(baiHat)
                .thuTu(thuTuMoi)
                .build());

        return getById(playlistId, currentUser);
    }

    @Override
    @Transactional
    public void removeSong(Long playlistId, Long baiHatId, NguoiDung currentUser) {
        Playlist playlist = findOrThrow(playlistId);
        checkOwnership(playlist, currentUser);

        if (!playlistBaiHatRepository.existsByPlaylistIdAndBaiHatId(playlistId, baiHatId)) {
            throw new AppException(ErrorCode.SONG_NOT_IN_PLAYLIST);
        }

        playlistBaiHatRepository.deleteByPlaylistIdAndBaiHatId(playlistId, baiHatId);
    }

    @Override
    @Transactional
    public PlaylistResponse reorder(Long playlistId, List<Long> baiHatIdsTheoThuTuMoi, NguoiDung currentUser) {
        Playlist playlist = findOrThrow(playlistId);
        checkOwnership(playlist, currentUser);

        List<PlaylistBaiHat> items = playlistBaiHatRepository.findByPlaylistIdOrderByThuTuAsc(playlistId);
        Map<Long, PlaylistBaiHat> byBaiHatId = items.stream()
                .collect(Collectors.toMap(item -> item.getBaiHat().getId(), item -> item));

        for (int i = 0; i < baiHatIdsTheoThuTuMoi.size(); i++) {
            Long baiHatId = baiHatIdsTheoThuTuMoi.get(i);
            PlaylistBaiHat item = byBaiHatId.get(baiHatId);
            if (item != null) {
                item.setThuTu(i);
                playlistBaiHatRepository.save(item);
            }
        }

        return getById(playlistId, currentUser);
    }

    // ===== helper =====

    private Playlist findOrThrow(Long id) {
        return playlistRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PLAYLIST_NOT_FOUND));
    }

    private void checkOwnership(Playlist playlist, NguoiDung currentUser) {
        if (!playlist.getNguoiDung().getId().equals(currentUser.getId())) {
            throw new AppException(ErrorCode.NOT_OWNER_OF_RESOURCE);
        }
    }

    private PlaylistResponse toResponseWithCount(Playlist playlist) {
        PlaylistResponse base = playlistMapper.toResponse(playlist);
        long count = playlistBaiHatRepository.countByPlaylistId(playlist.getId());

        return PlaylistResponse.builder()
                .id(base.getId())
                .nguoiDungId(base.getNguoiDungId())
                .tenPlaylist(base.getTenPlaylist())
                .anhCoverUrl(base.getAnhCoverUrl())
                .congKhai(base.getCongKhai())
                .soLuongBaiHat((int) count)
                .createdAt(base.getCreatedAt())
                .build();
    }
}