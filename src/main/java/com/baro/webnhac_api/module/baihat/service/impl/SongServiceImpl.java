package com.baro.webnhac_api.module.baihat.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.album.entity.Album;
import com.baro.webnhac_api.module.album.repository.AlbumRepository;
import com.baro.webnhac_api.module.baihat.dto.SongRequest;
import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import com.baro.webnhac_api.module.baihat.entity.BaiHat;
import com.baro.webnhac_api.module.baihat.entity.LichSuNghe;
import com.baro.webnhac_api.module.baihat.entity.YeuThichBaiHat;
import com.baro.webnhac_api.module.baihat.mapper.SongMapper;
import com.baro.webnhac_api.module.baihat.repository.BaiHatRepository;
import com.baro.webnhac_api.module.baihat.repository.LichSuNgheRepository;
import com.baro.webnhac_api.module.baihat.repository.YeuThichBaiHatRepository;
import com.baro.webnhac_api.module.baihat.service.SongService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.theloai.entity.TheLoai;
import com.baro.webnhac_api.module.theloai.repository.TheLoaiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SongServiceImpl implements SongService {

    private final BaiHatRepository baiHatRepository;
    private final AlbumRepository albumRepository;
    private final TheLoaiRepository theLoaiRepository;
    private final LichSuNgheRepository lichSuNgheRepository;
    private final YeuThichBaiHatRepository yeuThichBaiHatRepository;
    private final SongMapper songMapper;

    // TODO: chuyển sang đọc động từ bảng cau_hinh_he_thong khi làm module cauhinhhethong
    @Value("${app.song.min-seconds-to-count-view:30}")
    private int minSecondsToCountView;

    @Override
    public PageResponse<SongResponse> getApprovedSongs(int page, int limit, String search, Long theLoaiId) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        Page<BaiHat> songPage = baiHatRepository.searchApprovedSongs(TrangThaiDuyet.DA_DUYET, search, theLoaiId, pageable);
        return PageResponse.from(songPage.map(songMapper::toResponse));
    }

    @Override
    public SongResponse getById(Long id) {
        return songMapper.toResponse(findSongOrThrow(id));
    }

    @Override
    public SongResponse create(SongRequest request, NguoiDung nhacSi) {
        Album album = resolveAlbum(request.getAlbumId());
        TheLoai theLoai = resolveTheLoai(request.getTheLoaiId());

        BaiHat baiHat = BaiHat.builder()
                .tenBaiHat(request.getTenBaiHat())
                .nhacSi(nhacSi)
                .album(album)
                .theLoai(theLoai)
                .fileAudioId(request.getFileAudioId())
                .fileAudioUrl(request.getFileAudioUrl())
                .anhCoverId(request.getAnhCoverId())
                .anhCoverUrl(request.getAnhCoverUrl())
                .loiBaiHat(request.getLoiBaiHat())
                .thoiLuongGiay(request.getThoiLuongGiay())
                .ngayPhatHanh(request.getNgayPhatHanh())
                .trangThai(TrangThaiDuyet.CHO_DUYET)
                .build();

        return songMapper.toResponse(baiHatRepository.save(baiHat));
    }

    @Override
    public SongResponse update(Long id, SongRequest request, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);
        checkOwnership(baiHat, currentUser);

        baiHat.setTenBaiHat(request.getTenBaiHat());
        baiHat.setAlbum(resolveAlbum(request.getAlbumId()));
        baiHat.setTheLoai(resolveTheLoai(request.getTheLoaiId()));
        baiHat.setFileAudioId(request.getFileAudioId());
        baiHat.setFileAudioUrl(request.getFileAudioUrl());
        baiHat.setAnhCoverId(request.getAnhCoverId());
        baiHat.setAnhCoverUrl(request.getAnhCoverUrl());
        baiHat.setLoiBaiHat(request.getLoiBaiHat());
        baiHat.setThoiLuongGiay(request.getThoiLuongGiay());
        baiHat.setNgayPhatHanh(request.getNgayPhatHanh());

        if (baiHat.getTrangThai() == TrangThaiDuyet.DA_DUYET) {
            baiHat.setTrangThai(TrangThaiDuyet.CHO_DUYET);
        }

        return songMapper.toResponse(baiHatRepository.save(baiHat));
    }

    @Override
    public void delete(Long id, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);
        checkOwnership(baiHat, currentUser);
        baiHatRepository.delete(baiHat);
    }

    @Override
    public PageResponse<SongResponse> getPendingSongs(int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        Page<BaiHat> songPage = baiHatRepository.findByTrangThai(TrangThaiDuyet.CHO_DUYET, pageable);
        return PageResponse.from(songPage.map(songMapper::toResponse));
    }

    @Override
    public SongResponse approve(Long id, NguoiDung nguoiDuyet) {
        BaiHat baiHat = findSongOrThrow(id);
        baiHat.setTrangThai(TrangThaiDuyet.DA_DUYET);
        baiHat.setNguoiDuyet(nguoiDuyet);
        baiHat.setLyDoTuChoi(null);
        return songMapper.toResponse(baiHatRepository.save(baiHat));
    }

    @Override
    public SongResponse reject(Long id, String lyDoTuChoi, NguoiDung nguoiDuyet) {
        BaiHat baiHat = findSongOrThrow(id);
        baiHat.setTrangThai(TrangThaiDuyet.TU_CHOI);
        baiHat.setNguoiDuyet(nguoiDuyet);
        baiHat.setLyDoTuChoi(lyDoTuChoi);
        return songMapper.toResponse(baiHatRepository.save(baiHat));
    }

    @Override
    @Transactional
    public void playSong(Long id, Integer thoiGianNgheGiay, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);

        boolean hopLe = thoiGianNgheGiay != null && thoiGianNgheGiay >= minSecondsToCountView;

        LichSuNghe lichSuNghe = LichSuNghe.builder()
                .nguoiDung(currentUser)
                .baiHat(baiHat)
                .thoiGianNgheGiay(thoiGianNgheGiay)
                .daTinhView(hopLe)
                .build();
        lichSuNgheRepository.save(lichSuNghe);

        if (hopLe) {
            baiHat.setLuotNghe(baiHat.getLuotNghe() + 1);
            baiHatRepository.save(baiHat);
            // TODO: cộng tiền vào ví nhạc sĩ — sẽ nối vào WalletService khi làm module wallet
        }
    }

    @Override
    public void likeSong(Long id, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);

        if (yeuThichBaiHatRepository.existsByNguoiDungIdAndBaiHatId(currentUser.getId(), id)) {
            return; // đã thích rồi, không làm gì thêm
        }

        yeuThichBaiHatRepository.save(YeuThichBaiHat.builder()
                .nguoiDungId(currentUser.getId())
                .baiHatId(id)
                .build());

        baiHat.setLuotThich(baiHat.getLuotThich() + 1);
        baiHatRepository.save(baiHat);
    }

    @Override
    public void unlikeSong(Long id, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);

        if (!yeuThichBaiHatRepository.existsByNguoiDungIdAndBaiHatId(currentUser.getId(), id)) {
            return;
        }

        yeuThichBaiHatRepository.deleteByNguoiDungIdAndBaiHatId(currentUser.getId(), id);

        baiHat.setLuotThich(Math.max(0, baiHat.getLuotThich() - 1));
        baiHatRepository.save(baiHat);
    }

    @Override
    public PageResponse<SongResponse> getLikedSongs(int page, int limit, NguoiDung currentUser) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        Page<Long> baiHatIds = yeuThichBaiHatRepository.findBaiHatIdsByNguoiDungId(currentUser.getId(), pageable);

        Page<SongResponse> result = baiHatIds.map(baiHatId ->
                songMapper.toResponse(findSongOrThrow(baiHatId)));

        return PageResponse.from(result);
    }

    // ===== helper =====

    private BaiHat findSongOrThrow(Long id) {
        return baiHatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SONG_NOT_FOUND));
    }

    private Album resolveAlbum(Long albumId) {
        if (albumId == null) return null;
        return albumRepository.findById(albumId)
                .orElseThrow(() -> new AppException(ErrorCode.ALBUM_NOT_FOUND));
    }

    private TheLoai resolveTheLoai(Long theLoaiId) {
        if (theLoaiId == null) return null;
        return theLoaiRepository.findById(theLoaiId)
                .orElseThrow(() -> new AppException(ErrorCode.THE_LOAI_NOT_FOUND));
    }

    private void checkOwnership(BaiHat baiHat, NguoiDung currentUser) {
        boolean isOwner = baiHat.getNhacSi().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getVaiTro() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AppException(ErrorCode.NOT_OWNER_OF_RESOURCE);
        }
    }
}