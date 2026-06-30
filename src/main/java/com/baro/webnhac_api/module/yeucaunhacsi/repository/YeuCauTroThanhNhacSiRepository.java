package com.baro.webnhac_api.module.yeucaunhacsi.repository;

import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.module.yeucaunhacsi.entity.YeuCauTroThanhNhacSi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface YeuCauTroThanhNhacSiRepository extends JpaRepository<YeuCauTroThanhNhacSi, Long> {

    Page<YeuCauTroThanhNhacSi> findByTrangThai(TrangThaiDuyet trangThai, Pageable pageable);

    List<YeuCauTroThanhNhacSi> findByNguoiDungIdOrderByCreatedAtDesc(Long nguoiDungId);

    Optional<YeuCauTroThanhNhacSi> findFirstByNguoiDungIdAndTrangThai(Long nguoiDungId, TrangThaiDuyet trangThai);
}