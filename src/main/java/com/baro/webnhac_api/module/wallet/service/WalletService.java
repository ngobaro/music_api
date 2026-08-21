package com.baro.webnhac_api.module.wallet.service;

import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.wallet.dto.AdjustWalletRequest;
import com.baro.webnhac_api.module.wallet.dto.WalletResponse;

import java.math.BigDecimal;

public interface WalletService {

    WalletResponse getMyWallet(NguoiDung currentUser, int page, int limit);

    WalletResponse getWalletByArtistId(Long nhacSiId, int page, int limit);

    WalletResponse adjustWallet(Long nhacSiId, AdjustWalletRequest request);

    /**
     * Gọi từ SongServiceImpl khi bài hát đạt đủ lượt nghe hợp lệ
     */
    void congTienView(Long nhacSiId, Long baiHatId, BigDecimal soTien);
}