package com.baro.webnhac_api.module.binhluan.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.album.entity.Album;
import com.baro.webnhac_api.module.album.repository.AlbumRepository;
import com.baro.webnhac_api.module.baihat.entity.BaiHat;
import com.baro.webnhac_api.module.baihat.repository.BaiHatRepository;
import com.baro.webnhac_api.module.binhluan.dto.CommentRequest;
import com.baro.webnhac_api.module.binhluan.dto.CommentResponse;
import com.baro.webnhac_api.module.binhluan.entity.BinhLuan;
import com.baro.webnhac_api.module.binhluan.mapper.CommentMapper;
import com.baro.webnhac_api.module.binhluan.repository.BinhLuanRepository;
import com.baro.webnhac_api.module.binhluan.service.CommentService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final BinhLuanRepository binhLuanRepository;
    private final BaiHatRepository baiHatRepository;
    private final AlbumRepository albumRepository;
    private final CommentMapper commentMapper;

    @Override
    public PageResponse<CommentResponse> getComments(Long baiHatId, Long albumId, int page, int limit) {
        Pageable pageable = PagingConstants.of(page, limit);
        Page<BinhLuan> result;

        if (baiHatId != null) {
            result = binhLuanRepository.findByBaiHatIdAndTrangThaiOrderByCreatedAtAsc(
                    baiHatId, BinhLuan.TrangThaiBinhLuan.HIEN_THI, pageable);
        } else if (albumId != null) {
            result = binhLuanRepository.findByAlbumIdAndTrangThaiOrderByCreatedAtAsc(
                    albumId, BinhLuan.TrangThaiBinhLuan.HIEN_THI, pageable);
        } else {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Cần truyền baiHatId hoặc albumId");
        }

        return PageResponse.from(result.map(commentMapper::toResponse));
    }

    @Override
    public CommentResponse create(CommentRequest request, NguoiDung currentUser) {

        BaiHat baiHat = null;
        Album album = null;

        if (request.getBaiHatId() != null) {
            baiHat = baiHatRepository.findById(request.getBaiHatId())
                    .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));
        } else {
            album = albumRepository.findById(request.getAlbumId())
                    .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
        }

        BinhLuan binhLuanCha = null;
        if (request.getBinhLuanChaId() != null) {
            binhLuanCha = binhLuanRepository.findById(request.getBinhLuanChaId())
                    .orElseThrow(() -> new AppException(ErrorCode.PARENT_COMMENT_NOT_FOUND));
        }

        BinhLuan binhLuan = BinhLuan.builder()
                .nguoiDung(currentUser)
                .baiHat(baiHat)
                .album(album)
                .binhLuanCha(binhLuanCha)
                .noiDung(request.getNoiDung())
                .trangThai(BinhLuan.TrangThaiBinhLuan.HIEN_THI)
                .build();

        return commentMapper.toResponse(binhLuanRepository.save(binhLuan));
    }

    @Override
    public void delete(Long id, NguoiDung currentUser) {
        BinhLuan binhLuan = binhLuanRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

        boolean isOwner = binhLuan.getNguoiDung().getId().equals(currentUser.getId());
        boolean isModerator = currentUser.getVaiTro() == Role.ADMIN || currentUser.getVaiTro() == Role.STAFF;

        if (!isOwner && !isModerator) {
            throw new AppException(ErrorCode.NOT_OWNER_OF_RESOURCE);
        }

        binhLuanRepository.delete(binhLuan);
    }
}