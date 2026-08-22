package com.baro.webnhac_api.module.baihat.service.impl;

import com.baro.webnhac_api.common.appwrite.AppwriteFileService;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class SongServiceImpl implements SongService {

    private final BaiHatRepository baiHatRepository;
    private final AlbumRepository albumRepository;
    private final TheLoaiRepository theLoaiRepository;
    private final LichSuNgheRepository lichSuNgheRepository;
    private final YeuThichBaiHatRepository yeuThichBaiHatRepository;
    private final SongMapper songMapper;
    private final AppwriteFileService appwriteFileService;
    private final com.baro.webnhac_api.module.wallet.service.WalletService walletService;
    private final com.baro.webnhac_api.module.thongbao.service.NotificationService notificationService;

    @Value("${app.song.min-seconds-to-count-view:30}")
    private int minSecondsToCountView;

    @Value("${app.wallet.don-gia-moi-view:20}")
    private long donGiaMoiView;

    @Override
    public PageResponse<SongResponse> getApprovedSongs(int page, int limit, String search, Long theLoaiId, String sort) {
        Pageable pageable = PagingConstants.of(page, limit, resolveSongSort(sort));
        Page<BaiHat> songPage = baiHatRepository.searchApprovedSongs(TrangThaiDuyet.DA_DUYET, search, theLoaiId, pageable);
        return PageResponse.from(songPage.map(songMapper::toResponse));
    }

    private Sort resolveSongSort(String sort) {
        if ("popular".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "luotNghe");
        }
        if ("most_liked".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "luotThich");
        }
        return Sort.by(Sort.Direction.DESC, "createdAt");
    }

    @Override
    public SongResponse getById(Long id) {
        return songMapper.toResponse(findSongOrThrow(id));
    }

    @Override
    @Transactional
    public SongResponse create(SongRequest request, MultipartFile audioFile, MultipartFile coverFile, NguoiDung nhacSi) {
        if (audioFile == null || audioFile.isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Cần đính kèm file nhạc (audioFile)");
        }

        Album album = resolveAlbum(request.getAlbumId());
        TheLoai theLoai = resolveTheLoai(request.getTheLoaiId());

        // Upload audio
        AppwriteFileService.UploadResult audioUploaded;
        try {
            audioUploaded = appwriteFileService.uploadFile(audioFile);
            log.info("✅ Upload audio thành công - File ID: {}", audioUploaded.fileId());
        } catch (Exception e) {
            log.error("❌ Upload audio thất bại", e);
            throw new AppException(ErrorCode.UPLOAD_FAILED, "Upload file nhạc thất bại: " + e.getMessage());
        }

        // Upload cover (không bắt buộc)
        AppwriteFileService.UploadResult coverUploaded = null;
        if (coverFile != null && !coverFile.isEmpty()) {
            try {
                coverUploaded = appwriteFileService.uploadFile(coverFile);
                log.info("✅ Upload cover thành công - File ID: {}", coverUploaded.fileId());
            } catch (Exception e) {
                log.warn("⚠️ Upload cover thất bại, tiếp tục không ảnh bìa", e);
            }
        }

        BaiHat baiHat = BaiHat.builder()
                .tenBaiHat(request.getTenBaiHat())
                .nhacSi(nhacSi)
                .album(album)
                .theLoai(theLoai)
                .fileAudioId(audioUploaded.fileId())
                .fileAudioUrl(audioUploaded.fileUrl())
                .anhCoverId(coverUploaded != null ? coverUploaded.fileId() : null)
                .anhCoverUrl(coverUploaded != null ? coverUploaded.fileUrl() : null)
                .loiBaiHat(request.getLoiBaiHat())
                .thoiLuongGiay(request.getThoiLuongGiay())
                .ngayPhatHanh(request.getNgayPhatHanh())
                .trangThai(TrangThaiDuyet.DA_DUYET)
                .build();

        BaiHat saved = baiHatRepository.save(baiHat);
        log.info("✅ Lưu bài hát thành công vào DB - ID: {}", saved.getId());

        try {
            notificationService.sendToStaffAndAdmins(
                    com.baro.webnhac_api.module.thongbao.entity.ThongBao.LoaiThongBao.BAI_HAT_CHO_DUYET,
                    "Bài hát mới \"" + saved.getTenBaiHat() + "\" vừa được đăng, mời hậu kiểm", saved.getId());
        } catch (Exception e) {
            log.error("⚠️ Gửi thông báo cho Staff/Admin thất bại, không ảnh hưởng tới bài hát vừa lưu", e);
        }

        return songMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public SongResponse update(Long id, SongRequest request, MultipartFile audioFile, MultipartFile coverFile, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);
        checkOwnership(baiHat, currentUser);

        baiHat.setTenBaiHat(request.getTenBaiHat());
        baiHat.setAlbum(resolveAlbum(request.getAlbumId()));
        baiHat.setTheLoai(resolveTheLoai(request.getTheLoaiId()));
        baiHat.setLoiBaiHat(request.getLoiBaiHat());
        baiHat.setThoiLuongGiay(request.getThoiLuongGiay());
        baiHat.setNgayPhatHanh(request.getNgayPhatHanh());

        if (audioFile != null && !audioFile.isEmpty()) {
            String oldAudioId = baiHat.getFileAudioId();
            AppwriteFileService.UploadResult newAudio = appwriteFileService.uploadFile(audioFile);
            baiHat.setFileAudioId(newAudio.fileId());
            baiHat.setFileAudioUrl(newAudio.fileUrl());

            if (StringUtils.hasText(oldAudioId)) {
                safeDeleteFile(oldAudioId);
            }
        }

        if (coverFile != null && !coverFile.isEmpty()) {
            String oldCoverId = baiHat.getAnhCoverId();
            AppwriteFileService.UploadResult newCover = appwriteFileService.uploadFile(coverFile);
            baiHat.setAnhCoverId(newCover.fileId());
            baiHat.setAnhCoverUrl(newCover.fileUrl());

            if (StringUtils.hasText(oldCoverId)) {
                safeDeleteFile(oldCoverId);
            }
        }

        if (baiHat.getTrangThai() == TrangThaiDuyet.DA_DUYET) {
            baiHat.setTrangThai(TrangThaiDuyet.CHO_DUYET);
        }

        return songMapper.toResponse(baiHatRepository.save(baiHat));
    }

    @Override
    public void delete(Long id, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);
        checkOwnership(baiHat, currentUser);

        if (StringUtils.hasText(baiHat.getFileAudioId())) {
            safeDeleteFile(baiHat.getFileAudioId());
        }
        if (StringUtils.hasText(baiHat.getAnhCoverId())) {
            safeDeleteFile(baiHat.getAnhCoverId());
        }

        baiHatRepository.delete(baiHat);
    }

    @Override
    public PageResponse<SongResponse> getPendingSongs(int page, int limit) {
        // Bài hát đăng lên là public ngay, nên danh sách "hậu kiểm" cho Staff/Admin
        // hiển thị mọi bài chưa bị gỡ (khác TU_CHOI) để họ xác nhận hoặc gỡ xuống.
        Pageable pageable = PagingConstants.of(page, limit);
        Page<BaiHat> songPage = baiHatRepository.findByTrangThaiNot(TrangThaiDuyet.TU_CHOI, pageable);
        return PageResponse.from(songPage.map(songMapper::toResponse));
    }

    @Override
    public SongResponse approve(Long id, NguoiDung nguoiDuyet) {
        BaiHat baiHat = findSongOrThrow(id);
        baiHat.setTrangThai(TrangThaiDuyet.DA_DUYET);
        baiHat.setNguoiDuyet(nguoiDuyet);
        baiHat.setLyDoTuChoi(null);
        baiHatRepository.save(baiHat);

        notificationService.sendToUser(baiHat.getNhacSi(),
                com.baro.webnhac_api.module.thongbao.entity.ThongBao.LoaiThongBao.DUYET_BAI_HAT,
                "Bài hát \"" + baiHat.getTenBaiHat() + "\" đã được duyệt!", baiHat.getId());

        return songMapper.toResponse(baiHat);
    }

    @Override
    public SongResponse reject(Long id, String lyDoTuChoi, NguoiDung nguoiDuyet) {
        BaiHat baiHat = findSongOrThrow(id);
        baiHat.setTrangThai(TrangThaiDuyet.TU_CHOI);
        baiHat.setNguoiDuyet(nguoiDuyet);
        baiHat.setLyDoTuChoi(lyDoTuChoi);
        baiHatRepository.save(baiHat);

        notificationService.sendToUser(baiHat.getNhacSi(),
                com.baro.webnhac_api.module.thongbao.entity.ThongBao.LoaiThongBao.TU_CHOI_BAI_HAT,
                "Bài hát \"" + baiHat.getTenBaiHat() + "\" bị từ chối. Lý do: " + lyDoTuChoi, baiHat.getId());

        return songMapper.toResponse(baiHat);
    }

    @Override
    @Transactional
    public void playSong(Long id, Integer thoiGianNgheGiay, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);

        boolean hopLe = thoiGianNgheGiay != null && thoiGianNgheGiay >= minSecondsToCountView;

        // Nghe lại cùng 1 bài trong vòng 30 phút -> gộp vào lịch sử gần nhất (giống YouTube),
        // không tạo bản ghi lịch sử mới.
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        var recentEntry = lichSuNgheRepository
                .findTopByNguoiDungIdAndBaiHatIdOrderByCreatedAtDesc(currentUser.getId(), id)
                .filter(lsn -> lsn.getCreatedAt().isAfter(now.minusMinutes(30)));

        if (recentEntry.isPresent()) {
            LichSuNghe lichSuNghe = recentEntry.get();
            lichSuNghe.setThoiGianNgheGiay(thoiGianNgheGiay);
            lichSuNghe.setDaTinhView(lichSuNghe.getDaTinhView() || hopLe);
            lichSuNghe.setCreatedAt(now);
            lichSuNgheRepository.save(lichSuNghe);
        } else {
            LichSuNghe lichSuNghe = LichSuNghe.builder()
                    .nguoiDung(currentUser)
                    .baiHat(baiHat)
                    .thoiGianNgheGiay(thoiGianNgheGiay)
                    .daTinhView(hopLe)
                    .build();
            lichSuNgheRepository.save(lichSuNghe);
        }

        if (hopLe) {
            baiHat.setLuotNghe(baiHat.getLuotNghe() + 1);
            baiHatRepository.save(baiHat);

            try {
                walletService.congTienView(
                        baiHat.getNhacSi().getId(),
                        baiHat.getId(),
                        java.math.BigDecimal.valueOf(donGiaMoiView)
                );
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void likeSong(Long id, NguoiDung currentUser) {
        BaiHat baiHat = findSongOrThrow(id);

        if (yeuThichBaiHatRepository.existsByNguoiDungIdAndBaiHatId(currentUser.getId(), id)) {
            return;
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
        Pageable pageable = PagingConstants.of(page, limit);
        Page<Long> baiHatIds = yeuThichBaiHatRepository.findBaiHatIdsByNguoiDungId(currentUser.getId(), pageable);
        Page<SongResponse> result = baiHatIds.map(baiHatId ->
                songMapper.toResponse(findSongOrThrow(baiHatId)));
        return PageResponse.from(result);
    }

    @Override
    public PageResponse<SongResponse> getHistory(int page, int limit, NguoiDung currentUser) {
        Pageable pageable = PagingConstants.of(page, limit);
        Page<LichSuNghe> history = lichSuNgheRepository
                .findByNguoiDungIdOrderByCreatedAtDesc(currentUser.getId(), pageable);
        Page<SongResponse> result = history.map(lsn -> songMapper.toResponse(lsn.getBaiHat()));
        return PageResponse.from(result);
    }

    // ====================== HELPER ======================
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

    private void safeDeleteFile(String fileId) {
        try {
            appwriteFileService.deleteFile(fileId);
        } catch (Exception ignored) {
            log.warn("Safe delete failed for file: {}", fileId);
        }
    }
}