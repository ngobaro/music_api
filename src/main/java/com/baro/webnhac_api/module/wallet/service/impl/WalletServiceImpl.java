package com.baro.webnhac_api.module.wallet.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.wallet.dto.AdjustWalletRequest;
import com.baro.webnhac_api.module.wallet.dto.GiaoDichViResponse;
import com.baro.webnhac_api.module.wallet.dto.WalletResponse;
import com.baro.webnhac_api.module.wallet.entity.GiaoDichVi;
import com.baro.webnhac_api.module.wallet.entity.ViNhacSi;
import com.baro.webnhac_api.module.wallet.repository.GiaoDichViRepository;
import com.baro.webnhac_api.module.wallet.repository.ViNhacSiRepository;
import com.baro.webnhac_api.module.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final ViNhacSiRepository viNhacSiRepository;
    private final GiaoDichViRepository giaoDichViRepository;

    @Override
    public WalletResponse getMyWallet(NguoiDung currentUser, int page, int limit) {
        return getWalletByArtistId(currentUser.getId(), page, limit);
    }

    @Override
    public WalletResponse getWalletByArtistId(Long nhacSiId, int page, int limit) {
        ViNhacSi vi = findViOrThrow(nhacSiId);
        Page<GiaoDichVi> giaoDichs = giaoDichViRepository
                .findByViNhacSiIdOrderByCreatedAtDesc(vi.getId(), PagingConstants.of(page, limit));

        return WalletResponse.builder()
                .viId(vi.getId())
                .soDu(vi.getSoDu())
                .giaoDichs(PageResponse.from(giaoDichs.map(this::toGdResponse)))
                .build();
    }

    @Override
    @Transactional
    public WalletResponse adjustWallet(Long nhacSiId, AdjustWalletRequest request) {
        ViNhacSi vi = findViOrThrow(nhacSiId);

        BigDecimal delta = request.getLaCong() ? request.getSoTien() : request.getSoTien().negate();
        vi.setSoDu(vi.getSoDu().add(delta));
        viNhacSiRepository.save(vi);

        giaoDichViRepository.save(GiaoDichVi.builder()
                .viNhacSi(vi)
                .loaiGiaoDich(GiaoDichVi.LoaiGiaoDich.DIEU_CHINH)
                .soTien(delta)
                .moTa(request.getMoTa())
                .build());

        return getWalletByArtistId(nhacSiId, 1, 10);
    }

    @Override
    @Transactional
    public void congTienView(Long nhacSiId, Long baiHatId, BigDecimal soTien) {
        ViNhacSi vi = findViOrThrow(nhacSiId);
        vi.setSoDu(vi.getSoDu().add(soTien));
        viNhacSiRepository.save(vi);

        giaoDichViRepository.save(GiaoDichVi.builder()
                .viNhacSi(vi)
                .loaiGiaoDich(GiaoDichVi.LoaiGiaoDich.CONG_TIEN_VIEW)
                .soTien(soTien)
                .baiHatId(baiHatId)
                .moTa("Cộng tiền từ lượt nghe bài hát #" + baiHatId)
                .build());
    }

    private ViNhacSi findViOrThrow(Long nhacSiId) {
        return viNhacSiRepository.findByNhacSiId(nhacSiId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy ví nhạc sĩ"));
    }

    private GiaoDichViResponse toGdResponse(GiaoDichVi gd) {
        return GiaoDichViResponse.builder()
                .id(gd.getId())
                .loaiGiaoDich(gd.getLoaiGiaoDich())
                .soTien(gd.getSoTien())
                .baiHatId(gd.getBaiHatId())
                .moTa(gd.getMoTa())
                .createdAt(gd.getCreatedAt())
                .build();
    }
}