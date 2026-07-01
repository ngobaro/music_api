package com.baro.webnhac_api.module.baocaovipham.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.baocaovipham.dto.ReportRequest;
import com.baro.webnhac_api.module.baocaovipham.dto.ReportResponse;
import com.baro.webnhac_api.module.baocaovipham.entity.BaoCaoViPham;
import com.baro.webnhac_api.module.baocaovipham.mapper.ReportMapper;
import com.baro.webnhac_api.module.baocaovipham.repository.BaoCaoViPhamRepository;
import com.baro.webnhac_api.module.baocaovipham.service.ReportService;
import com.baro.webnhac_api.module.binhluan.entity.BinhLuan;
import com.baro.webnhac_api.module.binhluan.repository.BinhLuanRepository;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final BaoCaoViPhamRepository baoCaoViPhamRepository;
    private final BinhLuanRepository binhLuanRepository;
    private final ReportMapper reportMapper;

    @Override
    public ReportResponse create(ReportRequest request, NguoiDung currentUser) {
        BaoCaoViPham baoCao = BaoCaoViPham.builder()
                .nguoiBaoCao(currentUser)
                .loaiDoiTuong(request.getLoaiDoiTuong())
                .doiTuongId(request.getDoiTuongId())
                .lyDo(request.getLyDo())
                .trangThai(BaoCaoViPham.TrangThaiBaoCao.CHO_XU_LY)
                .build();

        return reportMapper.toResponse(baoCaoViPhamRepository.save(baoCao));
    }

    @Override
    public PageResponse<ReportResponse> getReports(int page, int limit, String trangThai) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);

        BaoCaoViPham.TrangThaiBaoCao trangThaiEnum = StringUtils.hasText(trangThai)
                ? BaoCaoViPham.TrangThaiBaoCao.valueOf(trangThai)
                : BaoCaoViPham.TrangThaiBaoCao.CHO_XU_LY;

        Page<BaoCaoViPham> result = baoCaoViPhamRepository.findByTrangThai(trangThaiEnum, pageable);
        return PageResponse.from(result.map(reportMapper::toResponse));
    }

    @Override
    public ReportResponse resolve(Long id, NguoiDung nguoiXuLy) {
        BaoCaoViPham baoCao = findOrThrow(id);

        baoCao.setTrangThai(BaoCaoViPham.TrangThaiBaoCao.DA_XU_LY);
        baoCao.setNguoiXuLy(nguoiXuLy);

        // Tự động ẩn nội dung vi phạm tương ứng (hiện hỗ trợ bình luận; album/bài hát xử lý qua module riêng)
        if (baoCao.getLoaiDoiTuong() == BaoCaoViPham.LoaiDoiTuong.BINH_LUAN) {
            binhLuanRepository.findById(baoCao.getDoiTuongId()).ifPresent(comment -> {
                comment.setTrangThai(BinhLuan.TrangThaiBinhLuan.DA_AN);
                binhLuanRepository.save(comment);
            });
        }

        return reportMapper.toResponse(baoCaoViPhamRepository.save(baoCao));
    }

    @Override
    public ReportResponse dismiss(Long id, NguoiDung nguoiXuLy) {
        BaoCaoViPham baoCao = findOrThrow(id);
        baoCao.setTrangThai(BaoCaoViPham.TrangThaiBaoCao.BO_QUA);
        baoCao.setNguoiXuLy(nguoiXuLy);
        return reportMapper.toResponse(baoCaoViPhamRepository.save(baoCao));
    }

    private BaoCaoViPham findOrThrow(Long id) {
        return baoCaoViPhamRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));
    }
}