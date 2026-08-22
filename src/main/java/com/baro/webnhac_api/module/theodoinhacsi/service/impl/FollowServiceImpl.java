package com.baro.webnhac_api.module.theodoinhacsi.service.impl;

import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.album.dto.AlbumResponse;
import com.baro.webnhac_api.module.album.mapper.AlbumMapper;
import com.baro.webnhac_api.module.album.repository.AlbumRepository;
import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import com.baro.webnhac_api.module.baihat.mapper.SongMapper;
import com.baro.webnhac_api.module.baihat.repository.BaiHatRepository;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistDashboardResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistProfileResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistSummaryResponse;
import com.baro.webnhac_api.module.theodoinhacsi.entity.TheoDoi;
import com.baro.webnhac_api.module.theodoinhacsi.mapper.ArtistMapper;
import com.baro.webnhac_api.module.theodoinhacsi.repository.TheoDoiRepository;
import com.baro.webnhac_api.module.theodoinhacsi.service.FollowService;
import com.baro.webnhac_api.module.wallet.repository.ViNhacSiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {

    private final TheoDoiRepository theoDoiRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final BaiHatRepository baiHatRepository;
    private final AlbumRepository albumRepository;
    private final ViNhacSiRepository viNhacSiRepository;

    private final ArtistMapper artistMapper;     // Mapper chính
    private final SongMapper songMapper;
    private final AlbumMapper albumMapper;

    @Override
    @Transactional
    public void follow(Long nhacSiId, NguoiDung currentUser) {
        if (!nguoiDungRepository.existsById(nhacSiId)) {
            throw new AppException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy nhạc sĩ");
        }

        if (theoDoiRepository.existsByNguoiDungIdAndNhacSiId(currentUser.getId(), nhacSiId)) {
            return;
        }

        theoDoiRepository.save(TheoDoi.builder()
                .nguoiDungId(currentUser.getId())
                .nhacSiId(nhacSiId)
                .build());
    }

    @Override
    @Transactional
    public void unfollow(Long nhacSiId, NguoiDung currentUser) {
        theoDoiRepository.deleteByNguoiDungIdAndNhacSiId(currentUser.getId(), nhacSiId);
    }

    @Override
    public ArtistProfileResponse getArtistProfile(Long nhacSiId) {
        NguoiDung nhacSi = nguoiDungRepository.findById(nhacSiId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy nhạc sĩ"));

        long soNguoiTheoDoi = theoDoiRepository.countByNhacSiId(nhacSiId);
        long tongLuotNghe = baiHatRepository.sumLuotNgheByNhacSiId(nhacSiId);

        List<SongResponse> baiHatNoiBat = baiHatRepository
                .findTop5ByNhacSiIdAndTrangThaiOrderByLuotNgheDesc(nhacSiId, TrangThaiDuyet.DA_DUYET)
                .stream().map(songMapper::toResponse).toList();

        List<SongResponse> baiHatGanDay = baiHatRepository
                .findTop5ByNhacSiIdAndTrangThaiOrderByCreatedAtDesc(nhacSiId, TrangThaiDuyet.DA_DUYET)
                .stream().map(songMapper::toResponse).toList();

        List<AlbumResponse> albums = albumRepository
                .findByNhacSiIdAndTrangThai(nhacSiId, TrangThaiDuyet.DA_DUYET)
                .stream().map(albumMapper::toResponse).toList();

        return artistMapper.toProfileResponse(nhacSi, soNguoiTheoDoi, tongLuotNghe, baiHatNoiBat, baiHatGanDay, albums);
    }

    @Override
    public ArtistDashboardResponse getMyDashboard(NguoiDung currentUser) {
        Long nhacSiId = currentUser.getId();

        BigDecimal soDu = viNhacSiRepository.findByNhacSiId(nhacSiId)
                .map(v -> v.getSoDu())
                .orElse(BigDecimal.ZERO);

        long soNguoiTheoDoi = theoDoiRepository.countByNhacSiId(nhacSiId);
        long tongLuotNghe = baiHatRepository.sumLuotNgheByNhacSiId(nhacSiId);
        long tongBaiHat = baiHatRepository.countByNhacSiId(nhacSiId);
        long baiHatChoDuyet = baiHatRepository.countByNhacSiIdAndTrangThai(nhacSiId, TrangThaiDuyet.CHO_DUYET);

        List<SongResponse> baiHatMoiNhat = baiHatRepository
                .findTop5ByNhacSiIdOrderByCreatedAtDesc(nhacSiId)
                .stream().map(songMapper::toResponse).toList();

        return artistMapper.toDashboardResponse(soNguoiTheoDoi, tongLuotNghe, tongBaiHat,
                baiHatChoDuyet, soDu, baiHatMoiNhat);
    }

    @Override
    public PageResponse<ArtistSummaryResponse> getArtists(String sort, int page, int limit, String search) {
        Pageable pageable = PagingConstants.of(page, limit);

        Page<NguoiDung> artistPage;
        if (search != null && !search.isBlank()) {
            artistPage = nguoiDungRepository.searchArtists(search, pageable);
        } else if ("recent".equalsIgnoreCase(sort)) {
            artistPage = nguoiDungRepository.findRecentArtists(pageable);
        } else {
            artistPage = nguoiDungRepository.findPopularArtists(pageable);
        }

        Page<ArtistSummaryResponse> result = artistPage.map(nhacSi -> {
            long soNguoiTheoDoi = theoDoiRepository.countByNhacSiId(nhacSi.getId());
            long tongLuotNghe = baiHatRepository.sumLuotNgheByNhacSiId(nhacSi.getId());
            return artistMapper.toSummaryResponse(nhacSi, soNguoiTheoDoi, tongLuotNghe);
        });

        return PageResponse.from(result);
    }
}
