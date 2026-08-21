package com.baro.webnhac_api.module.payment.repository;

import com.baro.webnhac_api.module.payment.entity.GiaoDichThanhToan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface GiaoDichThanhToanRepository extends JpaRepository<GiaoDichThanhToan, Long> {

    Optional<GiaoDichThanhToan> findByMaGiaoDich(String maGiaoDich);

    Page<GiaoDichThanhToan> findByNguoiDungIdOrderByCreatedAtDesc(Long nguoiDungId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(g.soTien), 0) FROM GiaoDichThanhToan g WHERE g.trangThai = 'THANH_CONG'")
    long sumRevenueThanhCong();

    long countByTrangThai(GiaoDichThanhToan.TrangThaiThanhToan trangThai);
}