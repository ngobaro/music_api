package com.baro.webnhac_api.module.wallet.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.wallet.dto.AdjustWalletRequest;
import com.baro.webnhac_api.module.wallet.dto.WalletResponse;
import com.baro.webnhac_api.module.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('NHAC_SI')")
    public ApiResponse<WalletResponse> getMyWallet(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @AuthenticationPrincipal NguoiDung currentUser
    ) {
        return ApiResponse.success(walletService.getMyWallet(currentUser, page, limit));
    }

    @GetMapping("/{nhacSiId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<WalletResponse> getWalletByArtist(
            @PathVariable Long nhacSiId,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit
    ) {
        return ApiResponse.success(walletService.getWalletByArtistId(nhacSiId, page, limit));
    }

    @PostMapping("/{nhacSiId}/adjust")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<WalletResponse> adjustWallet(@PathVariable Long nhacSiId,
                                                    @Valid @RequestBody AdjustWalletRequest request) {
        return ApiResponse.success("Điều chỉnh ví thành công", walletService.adjustWallet(nhacSiId, request));
    }
}