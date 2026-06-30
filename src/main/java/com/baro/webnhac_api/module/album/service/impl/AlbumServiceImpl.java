package com.baro.webnhac_api.module.album.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.album.dto.AlbumRequest;
import com.baro.webnhac_api.module.album.dto.AlbumResponse;
import com.baro.webnhac_api.module.album.entity.Album;
import com.baro.webnhac_api.module.album.mapper.AlbumMapper;
import com.baro.webnhac_api.module.album.repository.AlbumRepository;
import com.baro.webnhac_api.module.album.service.AlbumService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final AlbumMapper albumMapper;

    @Override
    public PageResponse<AlbumResponse> getApprovedAlbums(int page, int limit, String search) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);

        Page<Album> albumPage = StringUtils.hasText(search)
                ? albumRepository.findByTrangThaiAndTenAlbumContainingIgnoreCase(TrangThaiDuyet.DA_DUYET, search, pageable)
                : albumRepository.findByTrangThai(TrangThaiDuyet.DA_DUYET, pageable);

        return PageResponse.from(albumPage.map(albumMapper::toResponse));
    }

    @Override
    public AlbumResponse getById(Long id) {
        return albumMapper.toResponse(findAlbumOrThrow(id));
    }

    @Override
    public AlbumResponse create(AlbumRequest request, NguoiDung nhacSi) {
        Album album = Album.builder()
                .tenAlbum(request.getTenAlbum())
                .nhacSi(nhacSi)
                .anhCoverId(request.getAnhCoverId())
                .anhCoverUrl(request.getAnhCoverUrl())
                .moTa(request.getMoTa())
                .ngayPhatHanh(request.getNgayPhatHanh())
                .trangThai(TrangThaiDuyet.CHO_DUYET)
                .build();

        return albumMapper.toResponse(albumRepository.save(album));
    }

    @Override
    public AlbumResponse update(Long id, AlbumRequest request, NguoiDung currentUser) {
        Album album = findAlbumOrThrow(id);
        checkOwnership(album, currentUser);

        album.setTenAlbum(request.getTenAlbum());
        album.setAnhCoverId(request.getAnhCoverId());
        album.setAnhCoverUrl(request.getAnhCoverUrl());
        album.setMoTa(request.getMoTa());
        album.setNgayPhatHanh(request.getNgayPhatHanh());

        // Sửa nội dung sau khi đã duyệt -> đưa về hậu kiểm lại
        if (album.getTrangThai() == TrangThaiDuyet.DA_DUYET) {
            album.setTrangThai(TrangThaiDuyet.CHO_DUYET);
        }

        return albumMapper.toResponse(albumRepository.save(album));
    }

    @Override
    public void delete(Long id, NguoiDung currentUser) {
        Album album = findAlbumOrThrow(id);
        checkOwnership(album, currentUser);
        albumRepository.delete(album);
    }

    @Override
    public PageResponse<AlbumResponse> getPendingAlbums(int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        Page<Album> albumPage = albumRepository.findByTrangThai(TrangThaiDuyet.CHO_DUYET, pageable);
        return PageResponse.from(albumPage.map(albumMapper::toResponse));
    }

    @Override
    public AlbumResponse approve(Long id, NguoiDung nguoiDuyet) {
        Album album = findAlbumOrThrow(id);
        album.setTrangThai(TrangThaiDuyet.DA_DUYET);
        album.setNguoiDuyet(nguoiDuyet);
        album.setLyDoTuChoi(null);
        return albumMapper.toResponse(albumRepository.save(album));
    }

    @Override
    public AlbumResponse reject(Long id, String lyDoTuChoi, NguoiDung nguoiDuyet) {
        Album album = findAlbumOrThrow(id);
        album.setTrangThai(TrangThaiDuyet.TU_CHOI);
        album.setNguoiDuyet(nguoiDuyet);
        album.setLyDoTuChoi(lyDoTuChoi);
        return albumMapper.toResponse(albumRepository.save(album));
    }

    private Album findAlbumOrThrow(Long id) {
        return albumRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
    }

    /**
     * Chỉ chủ sở hữu album (nhạc sĩ tạo ra nó) hoặc ADMIN mới được sửa/xóa.
     */
    private void checkOwnership(Album album, NguoiDung currentUser) {
        boolean isOwner = album.getNhacSi().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getVaiTro() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AppException(ErrorCode.NOT_OWNER_OF_RESOURCE);
        }
    }
}