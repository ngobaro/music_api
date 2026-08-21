package com.baro.webnhac_api.module.payment.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.membership.entity.GoiThanhVienEntity;
import com.baro.webnhac_api.module.membership.repository.GoiThanhVienRepository;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import com.baro.webnhac_api.module.payment.dto.PaymentResponse;
import com.baro.webnhac_api.module.payment.dto.RevenueSummaryResponse;
import com.baro.webnhac_api.module.payment.dto.VnpayReturnRequest;
import com.baro.webnhac_api.module.payment.entity.GiaoDichThanhToan;
import com.baro.webnhac_api.module.payment.mapper.PaymentMapper;
import com.baro.webnhac_api.module.payment.repository.GiaoDichThanhToanRepository;
import com.baro.webnhac_api.module.payment.service.VnpayService;
import com.baro.webnhac_api.module.payment.service.VnpaySignatureUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VnpayServiceImpl implements VnpayService {

    @Value("${app.vnpay.tmn-code}")
    private String tmnCode;

    @Value("${app.vnpay.hash-secret}")
    private String hashSecret;

    @Value("${app.vnpay.pay-url}")
    private String payUrl;

    @Value("${app.vnpay.return-url}")
    private String returnUrl;

    private final GiaoDichThanhToanRepository giaoDichRepository;
    private final GoiThanhVienRepository goiThanhVienRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VnpaySignatureUtil signatureUtil;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public String createPaymentUrl(Long goiThanhVienId, NguoiDung currentUser, String ipAddr) {
        GoiThanhVienEntity goi = goiThanhVienRepository.findById(goiThanhVienId)
                .orElseThrow(() -> new AppException(ErrorCode.PLAN_NOT_FOUND));

        String txnRef = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String ngayTao = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // VNPay yêu cầu số tiền * 100 (đơn vị xu)
        long soTienVnd = goi.getGia().longValue() * 100;

        // Lưu giao dịch vào DB với trạng thái CHO_THANH_TOAN
        GiaoDichThanhToan giaoDich = GiaoDichThanhToan.builder()
                .nguoiDung(currentUser)
                .goiThanhVien(goi)
                .maGiaoDich(txnRef)
                .soTien(goi.getGia())
                .trangThai(GiaoDichThanhToan.TrangThaiThanhToan.CHO_THANH_TOAN)
                .build();
        giaoDichRepository.save(giaoDich);

        // Build params VNPay
        Map<String, String> vnpParams = new HashMap<>();
        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_TmnCode", tmnCode);
        vnpParams.put("vnp_Amount", String.valueOf(soTienVnd));
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_TxnRef", txnRef);
        vnpParams.put("vnp_OrderInfo", "Thanh toan goi " + goi.getTenGoi().name());
        vnpParams.put("vnp_OrderType", "250000");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_ReturnUrl", returnUrl);
        vnpParams.put("vnp_IpAddr", ipAddr);
        vnpParams.put("vnp_CreateDate", ngayTao);

        // Ký checksum
        String secureHash = signatureUtil.hashAllFields(vnpParams, hashSecret);
        vnpParams.put("vnp_SecureHash", secureHash);

        // Build URL
        StringBuilder query = new StringBuilder();
        new TreeMap<>(vnpParams).forEach((k, v) -> {
            if (!query.isEmpty()) query.append("&");
            query.append(URLEncoder.encode(k, StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(v, StandardCharsets.UTF_8));
        });

        return payUrl + "?" + query;
    }

    @Override
    @Transactional
    public PaymentResponse handleReturn(VnpayReturnRequest returnRequest) {
        GiaoDichThanhToan giaoDich = giaoDichRepository
                .findByMaGiaoDich(returnRequest.getVnp_TxnRef())
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        // Chỉ xử lý nếu còn đang CHO_THANH_TOAN (IPN có thể đã xử lý trước)
        if (giaoDich.getTrangThai() == GiaoDichThanhToan.TrangThaiThanhToan.CHO_THANH_TOAN) {
            processPaymentResult(giaoDich, returnRequest.getVnp_ResponseCode(),
                    returnRequest.getVnp_TransactionNo());
        }

        return paymentMapper.toResponse(giaoDich);
    }

    @Override
    @Transactional
    public void handleIpn(Map<String, String> params) {
        String txnRef = params.get("vnp_TxnRef");
        String responseCode = params.get("vnp_ResponseCode");
        String transactionNo = params.get("vnp_TransactionNo");
        String secureHash = params.remove("vnp_SecureHash");

        // Xác minh chữ ký
        String expectedHash = signatureUtil.hashAllFields(params, hashSecret);
        if (!expectedHash.equals(secureHash)) {
            throw new AppException(ErrorCode.INVALID_SIGNATURE);
        }

        giaoDichRepository.findByMaGiaoDich(txnRef).ifPresent(giaoDich -> {
            if (giaoDich.getTrangThai() == GiaoDichThanhToan.TrangThaiThanhToan.CHO_THANH_TOAN) {
                processPaymentResult(giaoDich, responseCode, transactionNo);
            }
        });
    }

    @Override
    public PageResponse<PaymentResponse> getMyPayments(int page, int limit, NguoiDung currentUser) {
        var pageable = PagingConstants.of(page, limit);
        var result = giaoDichRepository.findByNguoiDungIdOrderByCreatedAtDesc(currentUser.getId(), pageable);
        return PageResponse.from(result.map(paymentMapper::toResponse));
    }

    @Override
    public PageResponse<PaymentResponse> getAllPayments(int page, int limit) {
        var pageable = PagingConstants.of(page, limit);
        var result = giaoDichRepository.findAll(pageable);
        return PageResponse.from(result.map(paymentMapper::toResponse));
    }

    @Override
    public RevenueSummaryResponse getRevenueSummary() {
        return RevenueSummaryResponse.builder()
                .tongDoanhThu(giaoDichRepository.sumRevenueThanhCong())
                .soGiaoDichThanhCong(giaoDichRepository.countByTrangThai(GiaoDichThanhToan.TrangThaiThanhToan.THANH_CONG))
                .build();
    }

    // ===== helper =====

    private void processPaymentResult(GiaoDichThanhToan giaoDich, String responseCode, String transactionNo) {
        boolean thanhCong = "00".equals(responseCode);

        giaoDich.setNoiDungPhanHoi(responseCode);
        giaoDich.setMaGiaoDichVnpay(transactionNo);

        if (thanhCong) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime hetHan = now.plusDays(giaoDich.getGoiThanhVien().getThoiHanNgay());

            giaoDich.setTrangThai(GiaoDichThanhToan.TrangThaiThanhToan.THANH_CONG);
            giaoDich.setNgayThanhToan(now);
            giaoDich.setNgayBatDauGoi(now);
            giaoDich.setNgayKetThucGoi(hetHan);
            giaoDichRepository.save(giaoDich);

            // Nâng cấp gói thành viên cho user
            NguoiDung user = giaoDich.getNguoiDung();
            user.setGoiThanhVien(giaoDich.getGoiThanhVien().getTenGoi());
            user.setNgayHetHanGoi(hetHan);
            nguoiDungRepository.save(user);
        } else {
            giaoDich.setTrangThai(GiaoDichThanhToan.TrangThaiThanhToan.THAT_BAI);
            giaoDichRepository.save(giaoDich);
        }
    }
}