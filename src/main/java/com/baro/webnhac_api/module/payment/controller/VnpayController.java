package com.baro.webnhac_api.module.payment.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.payment.dto.PaymentResponse;
import com.baro.webnhac_api.module.payment.dto.RevenueSummaryResponse;
import com.baro.webnhac_api.module.payment.dto.VnpayReturnRequest;
import com.baro.webnhac_api.module.payment.service.VnpayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class VnpayController {

    private final VnpayService vnpayService;

    /**
     * Tạo URL thanh toán VNPay → FE redirect user sang trang sandbox VNPay
     */
    @PostMapping("/vnpay/create")
    public ApiResponse<String> createPayment(@RequestParam Long goiThanhVienId,
                                             @AuthenticationPrincipal NguoiDung currentUser,
                                             HttpServletRequest request) {
        String ipAddr = getClientIp(request);
        String payUrl = vnpayService.createPaymentUrl(goiThanhVienId, currentUser, ipAddr);
        return ApiResponse.success("Tạo URL thanh toán thành công", payUrl);
    }

    /**
     * VNPay redirect về sau khi user thanh toán (FE hiển thị kết quả)
     */
    @GetMapping("/vnpay/return")
    public ApiResponse<PaymentResponse> handleReturn(VnpayReturnRequest returnRequest) {
        return ApiResponse.success(vnpayService.handleReturn(returnRequest));
    }

    /**
     * VNPay gọi server-to-server xác nhận giao dịch (IPN)
     * — không cần auth, VNPay gọi thẳng vào endpoint này
     */
    @PostMapping("/vnpay/ipn")
    public String handleIpn(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((k, v) -> params.put(k, v[0]));

        try {
            vnpayService.handleIpn(params);
            return "{\"RspCode\":\"00\",\"Message\":\"Confirm Success\"}";
        } catch (Exception e) {
            return "{\"RspCode\":\"99\",\"Message\":\"" + e.getMessage() + "\"}";
        }
    }

    /**
     * Lịch sử thanh toán của user hiện tại
     */
    @GetMapping("/me")
    public ApiResponse<PageResponse<PaymentResponse>> getMyPayments(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @AuthenticationPrincipal NguoiDung currentUser
    ) {
        return ApiResponse.success(vnpayService.getMyPayments(page, limit, currentUser));
    }

    /**
     * Lịch sử thanh toán toàn hệ thống (Admin xem doanh thu)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<PaymentResponse>> getAllPayments(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit
    ) {
        return ApiResponse.success(vnpayService.getAllPayments(page, limit));
    }

    /**
     * Tổng doanh thu + số giao dịch thành công (Admin xem tổng quan)
     */
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<RevenueSummaryResponse> getRevenueSummary() {
        return ApiResponse.success(vnpayService.getRevenueSummary());
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
        return ip;
    }
}