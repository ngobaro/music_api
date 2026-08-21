package com.baro.webnhac_api.module.payment.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.payment.dto.PaymentResponse;
import com.baro.webnhac_api.module.payment.dto.RevenueSummaryResponse;
import com.baro.webnhac_api.module.payment.dto.VnpayReturnRequest;

import java.util.Map;

public interface VnpayService {

    String createPaymentUrl(Long goiThanhVienId, NguoiDung currentUser, String ipAddr);

    PaymentResponse handleReturn(VnpayReturnRequest returnRequest);

    void handleIpn(Map<String, String> params);

    PageResponse<PaymentResponse> getMyPayments(int page, int limit, NguoiDung currentUser);

    PageResponse<PaymentResponse> getAllPayments(int page, int limit);

    RevenueSummaryResponse getRevenueSummary();
}