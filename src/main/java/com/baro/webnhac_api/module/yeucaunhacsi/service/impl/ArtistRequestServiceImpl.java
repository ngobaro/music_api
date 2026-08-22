package com.baro.webnhac_api.module.yeucaunhacsi.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import com.baro.webnhac_api.module.thongbao.entity.ThongBao;
import com.baro.webnhac_api.module.thongbao.service.NotificationService;
import com.baro.webnhac_api.module.wallet.entity.ViNhacSi;
import com.baro.webnhac_api.module.wallet.repository.ViNhacSiRepository;
import com.baro.webnhac_api.module.yeucaunhacsi.dto.ArtistRequestDto;
import com.baro.webnhac_api.module.yeucaunhacsi.dto.ArtistRequestResponse;
import com.baro.webnhac_api.module.yeucaunhacsi.entity.YeuCauTroThanhNhacSi;
import com.baro.webnhac_api.module.yeucaunhacsi.mapper.ArtistRequestMapper;
import com.baro.webnhac_api.module.yeucaunhacsi.repository.YeuCauTroThanhNhacSiRepository;
import com.baro.webnhac_api.module.yeucaunhacsi.service.ArtistRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistRequestServiceImpl implements ArtistRequestService {

    private final YeuCauTroThanhNhacSiRepository artistRequestRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final ViNhacSiRepository viNhacSiRepository;
    private final ArtistRequestMapper artistRequestMapper;
    private final NotificationService notificationService;

    @Override
    public ArtistRequestResponse createRequest(ArtistRequestDto request, NguoiDung currentUser) {

        if (currentUser.getVaiTro() == Role.NHAC_SI) {
            throw new AppException(ErrorCode.ALREADY_ARTIST);
        }

        artistRequestRepository.findFirstByNguoiDungIdAndTrangThai(currentUser.getId(), TrangThaiDuyet.CHO_DUYET)
                .ifPresent(r -> {
                    throw new AppException(ErrorCode.ARTIST_REQUEST_ALREADY_PENDING);
                });

        YeuCauTroThanhNhacSi entity = YeuCauTroThanhNhacSi.builder()
                .nguoiDung(currentUser)
                .tenNgheSi(request.getTenNgheSi())
                .moTa(request.getMoTa())
                .trangThai(TrangThaiDuyet.CHO_DUYET)
                .build();

        YeuCauTroThanhNhacSi saved = artistRequestRepository.save(entity);

        notificationService.sendToStaffAndAdmins(ThongBao.LoaiThongBao.YEU_CAU_NHAC_SI_MOI,
                "Có yêu cầu trở thành nhạc sĩ mới từ \"" + request.getTenNgheSi() + "\"", saved.getId());

        return artistRequestMapper.toResponse(saved);
    }

    @Override
    public List<ArtistRequestResponse> getMyRequests(NguoiDung currentUser) {
        return artistRequestRepository.findByNguoiDungIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                .map(artistRequestMapper::toResponse)
                .toList();
    }

    @Override
    public PageResponse<ArtistRequestResponse> getPendingRequests(int page, int limit) {
        Pageable pageable = PagingConstants.of(page, limit);
        Page<YeuCauTroThanhNhacSi> result = artistRequestRepository.findByTrangThai(TrangThaiDuyet.CHO_DUYET, pageable);
        return PageResponse.from(result.map(artistRequestMapper::toResponse));
    }

    @Override
    @Transactional
    public ArtistRequestResponse approve(Long id, NguoiDung nguoiDuyet) {
        YeuCauTroThanhNhacSi request = findOrThrow(id);

        request.setTrangThai(TrangThaiDuyet.DA_DUYET);
        request.setNguoiDuyet(nguoiDuyet);
        request.setLyDoTuChoi(null);
        artistRequestRepository.save(request);

        // Nâng cấp role user thành NHAC_SI
        NguoiDung nguoiDung = request.getNguoiDung();
        nguoiDung.setVaiTro(Role.NHAC_SI);
        nguoiDungRepository.save(nguoiDung);

        // Tạo ví nhạc sĩ nếu chưa có
        if (!viNhacSiRepository.existsByNhacSiId(nguoiDung.getId())) {
            viNhacSiRepository.save(ViNhacSi.builder().nhacSi(nguoiDung).build());
        }

        return artistRequestMapper.toResponse(request);
    }

    @Override
    public ArtistRequestResponse reject(Long id, String lyDoTuChoi, NguoiDung nguoiDuyet) {
        YeuCauTroThanhNhacSi request = findOrThrow(id);
        request.setTrangThai(TrangThaiDuyet.TU_CHOI);
        request.setNguoiDuyet(nguoiDuyet);
        request.setLyDoTuChoi(lyDoTuChoi);
        return artistRequestMapper.toResponse(artistRequestRepository.save(request));
    }

    private YeuCauTroThanhNhacSi findOrThrow(Long id) {
        return artistRequestRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ARTIST_REQUEST_NOT_FOUND));
    }
}